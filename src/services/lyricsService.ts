import { Capacitor, CapacitorHttp } from '@capacitor/core';
import { LyricsContent, LyricsSource, SyncedLyricLine, SyncedLyricWord } from '../types/music';
import {
  clearAllLyricsInDb,
  countLyricsInDb,
  deleteLyricsFromDb,
  getLyricsFromDb,
  upsertLyricsInDb,
} from './db';

const LRC_TIMESTAMP_REGEX = /\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]/g;
const INLINE_WORD_TIMESTAMP_REGEX = /<(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?>/g;
const AUDIO_EXT_REGEX = /\.(mp3|flac|m4a|wav|ogg|opus|aac|wma|alac)$/i;
const LEADING_TRACK_NUM_REGEX = /^\d{1,2}(?:-\d{1,2})?\s*(?:[.)]\s*|-\s+)/;
const BRACKET_TAG_REGEX = /\s*\[[^\]]*]/g;
const PAREN_NOISE_REGEX =
  /\s*\([^)]*(?:\bfeat\.?|\bft\.?|\bfeaturing|\bwith\b|\bofficial|\blyric|\baudio|\bvideo|\bremaster|\blive\b|\bacoustic|\bradio\s+edit|\bexplicit|\bclean\b|\bdeluxe|\banniversary|\bbonus|\bmono\b|\bstereo\b|\bsingle\s+version|\balbum\s+version)[^)]*\)/gi;
const TRAILING_DASH_TAG_REGEX =
  /\s+[-–—]\s+(?:feat\.?|ft\.?|featuring|remaster(?:ed)?(?:\s+\d{4})?|live(?:\s+at.*)?|radio\s+edit|acoustic(?:\s+version)?|explicit|clean|deluxe.*|single\s+version|album\s+version|\d{4}\s+remaster).*$/i;
const INLINE_FEAT_REGEX = /\s+(?:feat\.?|ft\.?|featuring)\s+.*$/i;
const ARTIST_SPLIT_REGEX = /\s*(?:,|;|\/|&|\+|\bx\b|\bvs\.?\b|\bwith\b)\s*/i;
const WHITESPACE_REGEX = /\s+/g;
const PAROLES_HEADER_REGEX = /^Paroles de la chanson .+ par .+\n+/i;
const NON_ALNUM_REGEX = /[^\p{L}\p{N}\s]/gu;

const UNKNOWN_ARTIST_VALUES = new Set([
  '',
  '<unknown>',
  'unknown',
  'unknown artist',
  'various artists',
  'v.a.',
  'va',
]);

const UNKNOWN_ALBUM_VALUES = new Set([
  '',
  '<unknown>',
  'unknown',
  'unknown album',
  'music',
  'downloads',
]);

function parseTimestampMs(minRaw: string, secRaw: string, fracRaw = ''): number {
  const min = parseInt(minRaw, 10) || 0;
  const sec = parseInt(secRaw, 10) || 0;
  let msPart = 0;
  if (fracRaw.length === 1) msPart = (parseInt(fracRaw, 10) || 0) * 100;
  else if (fracRaw.length === 2) msPart = (parseInt(fracRaw, 10) || 0) * 10;
  else if (fracRaw.length >= 3) msPart = parseInt(fracRaw.slice(0, 3), 10) || 0;
  return min * 60_000 + sec * 1_000 + msPart;
}

function parseEnhancedWordSegments(
  lineBody: string,
  lineTimeMs: number
): { text: string; words: SyncedLyricWord[] } {
  const wordMatches = Array.from(lineBody.matchAll(INLINE_WORD_TIMESTAMP_REGEX));
  if (wordMatches.length === 0) {
    return { text: lineBody.trim(), words: [] };
  }

  const rawSegments: Array<{ startMs: number; chunk: string }> = [];
  const firstStart = wordMatches[0].index ?? 0;
  if (firstStart > 0) {
    const leading = lineBody.slice(0, firstStart);
    if (leading.trim().length > 0) {
      rawSegments.push({ startMs: lineTimeMs, chunk: leading.trimStart() });
    }
  }

  wordMatches.forEach((m, idx) => {
    const startMs = parseTimestampMs(m[1], m[2], m[3] || '');
    const contentStart = (m.index ?? 0) + m[0].length;
    const contentEnd = idx + 1 < wordMatches.length ? wordMatches[idx + 1].index ?? lineBody.length : lineBody.length;
    const chunk = lineBody.slice(contentStart, contentEnd);
    rawSegments.push({ startMs, chunk });
  });

  const words: SyncedLyricWord[] = [];
  for (let i = 0; i < rawSegments.length; i++) {
    const { startMs, chunk } = rawSegments[i];
    if (chunk.length === 0) {
      if (words.length > 0 && words[words.length - 1].endTimeMs === undefined) {
        words[words.length - 1].endTimeMs = startMs;
      }
      continue;
    }
    const nextTime = rawSegments[i + 1]?.startMs;
    words.push({
      timeMs: startMs,
      endTimeMs: nextTime,
      text: chunk,
    });
  }

  if (words.length > 0) {
    const last = words[words.length - 1];
    const trimmedLast = last.text.trimEnd();
    if (!trimmedLast) words.pop();
    else last.text = trimmedLast;
  }
  if (words.length > 0) {
    words[0].text = words[0].text.trimStart();
  }

  const cleanText = words.map((w) => w.text).join('').trim();
  return { text: cleanText, words };
}

export function parseLrc(rawLrc: string | null | undefined): SyncedLyricLine[] {
  if (!rawLrc || !rawLrc.trim()) return [];
  const result: SyncedLyricLine[] = [];

  for (const line of rawLrc.split(/\r?\n/)) {
    const matches = Array.from(line.matchAll(LRC_TIMESTAMP_REGEX));
    if (matches.length === 0) continue;
    const lastMatch = matches[matches.length - 1];
    const rawBody = line.slice((lastMatch.index ?? 0) + lastMatch[0].length);
    const firstLineMs = parseTimestampMs(matches[0][1], matches[0][2], matches[0][3] || '');
    const { text, words } = parseEnhancedWordSegments(rawBody, firstLineMs);
    if (!text) continue;

    for (const m of matches) {
      const timeMs = parseTimestampMs(m[1], m[2], m[3] || '');
      result.push({
        timeMs,
        text,
        words: matches.length === 1 ? words : [],
      });
    }
  }

  return result.sort((a, b) => a.timeMs - b.timeMs);
}

export function buildLyricsTrackKey(title: string, artist: string): string {
  return `${title.trim().toLowerCase()}::${artist.trim().toLowerCase()}`;
}

export function cleanTrackTitle(raw: string, aggressive = true): string {
  let s = raw
    .trim()
    .replace(/_/g, ' ')
    .replace(AUDIO_EXT_REGEX, '')
    .replace(LEADING_TRACK_NUM_REGEX, '')
    .replace(BRACKET_TAG_REGEX, '')
    .replace(PAREN_NOISE_REGEX, '')
    .replace(INLINE_FEAT_REGEX, '')
    .trim();

  if (aggressive) {
    s = s.replace(TRAILING_DASH_TAG_REGEX, '').trim();
  }
  return s.replace(WHITESPACE_REGEX, ' ').trim();
}

export function cleanArtistName(raw: string): string {
  const trimmed = raw.trim();
  if (UNKNOWN_ARTIST_VALUES.has(trimmed.toLowerCase())) return '';
  return trimmed
    .replace(BRACKET_TAG_REGEX, '')
    .replace(PAREN_NOISE_REGEX, '')
    .replace(INLINE_FEAT_REGEX, '')
    .replace(WHITESPACE_REGEX, ' ')
    .trim();
}

function extractPrimaryArtist(cleanArtist: string): string {
  if (!cleanArtist.trim()) return '';
  const parts = cleanArtist.split(ARTIST_SPLIT_REGEX).filter((p) => p.trim().length > 0);
  return parts[0]?.trim() || '';
}

interface NormalizedTrackQuery {
  cleanTitle: string;
  rawCleanTitle: string;
  cleanArtist: string;
  primaryArtist: string;
}

function normalizeTrackQuery(rawTitle: string, rawArtist: string): NormalizedTrackQuery {
  let artist = cleanArtistName(rawArtist);
  let titleStep = rawTitle
    .trim()
    .replace(AUDIO_EXT_REGEX, '')
    .replace(LEADING_TRACK_NUM_REGEX, '')
    .trim();

  if (!artist && titleStep.includes(' - ')) {
    const idx = titleStep.indexOf(' - ');
    const possibleArtist = cleanArtistName(titleStep.slice(0, idx));
    const possibleTitle = titleStep.slice(idx + 3).trim();
    if (
      possibleArtist &&
      possibleTitle &&
      !possibleArtist.toLowerCase().startsWith('disc ')
    ) {
      artist = possibleArtist;
      titleStep = possibleTitle;
    }
  }

  const rawCleanTitle = cleanTrackTitle(titleStep, false);
  const cleanTitle = cleanTrackTitle(titleStep, true) || rawCleanTitle;
  const primaryArtist = extractPrimaryArtist(artist) || artist;

  return {
    cleanTitle,
    rawCleanTitle,
    cleanArtist: artist,
    primaryArtist,
  };
}

function cleanFetchedLyricsText(raw: string): string {
  return raw
    .replace(/\r\n/g, '\n')
    .replace(/\r/g, '\n')
    .replace(PAROLES_HEADER_REGEX, '')
    .replace(/&amp;/g, '&')
    .replace(/&#39;/g, "'")
    .replace(/&apos;/g, "'")
    .replace(/&quot;/g, '"')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

function normalizeForComparison(text: string): string {
  return text
    .toLowerCase()
    .replace(NON_ALNUM_REGEX, ' ')
    .replace(WHITESPACE_REGEX, ' ')
    .trim();
}

function tokenOverlapRatio(a: string, b: string): number {
  const tokensA = new Set(normalizeForComparison(a).split(' ').filter(Boolean));
  const tokensB = new Set(normalizeForComparison(b).split(' ').filter(Boolean));
  if (tokensA.size === 0 || tokensB.size === 0) return 0;
  let common = 0;
  for (const t of tokensA) {
    if (tokensB.has(t)) common++;
  }
  return common / Math.max(tokensA.size, tokensB.size);
}

interface RemoteLyricsPayload {
  plainLyrics: string;
  rawSyncedLrc: string | null;
  sourceName: string;
}

interface LrcLibItem {
  instrumental?: boolean;
  syncedLyrics?: string;
  plainLyrics?: string;
  trackName?: string;
  name?: string;
  artistName?: string;
  duration?: number;
}

function pickBestLrcLibCandidate(
  items: LrcLibItem[],
  targetTitle: string,
  targetArtist: string,
  primaryArtist: string,
  targetDurationSec: number
): (RemoteLyricsPayload & { score: number }) | null {
  const normTargetTitle = normalizeForComparison(targetTitle);
  const normTargetArtist = normalizeForComparison(targetArtist);
  const normPrimaryArtist = normalizeForComparison(primaryArtist);

  let best: (RemoteLyricsPayload & { score: number }) | null = null;

  for (const item of items) {
    if (!item || item.instrumental) continue;
    const synced = item.syncedLyrics?.trim() || null;
    const parsedSynced = parseLrc(synced);
    const plainRaw = cleanFetchedLyricsText(item.plainLyrics || '');
    const plain = plainRaw || parsedSynced.map((l) => l.text).join('\n');
    if (!plain && parsedSynced.length === 0) continue;

    const candTitle = item.trackName || item.name || '';
    const candArtist = item.artistName || '';
    const normCandTitle = normalizeForComparison(cleanTrackTitle(candTitle));
    const normCandArtist = normalizeForComparison(cleanArtistName(candArtist));

    let score = 0;
    if (normCandTitle === normTargetTitle && normTargetTitle) {
      score += 100;
    } else if (normCandTitle.includes(normTargetTitle) || normTargetTitle.includes(normCandTitle)) {
      score += 65;
    } else {
      score += Math.floor(tokenOverlapRatio(normCandTitle, normTargetTitle) * 60);
    }

    if (score < 30) continue;

    if (normTargetArtist) {
      let artistScore = 0;
      if (
        normCandArtist === normTargetArtist ||
        (normPrimaryArtist && normCandArtist === normPrimaryArtist)
      ) {
        artistScore = 80;
      } else if (
        normCandArtist.includes(normTargetArtist) ||
        normTargetArtist.includes(normCandArtist) ||
        (normPrimaryArtist &&
          (normCandArtist.includes(normPrimaryArtist) || normPrimaryArtist.includes(normCandArtist)))
      ) {
        artistScore = 55;
      } else {
        const overlap = Math.max(
          tokenOverlapRatio(normCandArtist, normTargetArtist),
          normPrimaryArtist ? tokenOverlapRatio(normCandArtist, normPrimaryArtist) : 0
        );
        artistScore = overlap > 0 ? Math.floor(overlap * 50) : -70;
      }
      score += artistScore;
      if (artistScore < 0 && score < 55) continue;
    }

    if (parsedSynced.length > 0) {
      score += 40;
      if (parsedSynced.some((l) => l.words.length > 0)) {
        score += 15;
      }
    }

    const candDuration = typeof item.duration === 'number' ? Math.round(item.duration) : -1;
    if (targetDurationSec > 0 && candDuration > 0) {
      const diff = Math.abs(candDuration - targetDurationSec);
      if (diff <= 3) score += 25;
      else if (diff <= 10) score += 15;
      else if (diff <= 25) score += 5;
      else if (diff > 60) score -= 25;
    }

    if (!best || score > best.score) {
      best = {
        score,
        plainLyrics: plain,
        rawSyncedLrc: parsedSynced.length > 0 ? synced : null,
        sourceName: 'LRCLIB',
      };
    }
  }

  return best;
}

interface ErrorTracker {
  sawAnySuccessfulHttpResponse: boolean;
  sawNetworkError: boolean;
}

async function fetchUrl(url: string, tracker: ErrorTracker): Promise<string | null> {
  if (Capacitor.isNativePlatform()) {
    try {
      const nativeRes = await CapacitorHttp.get({
        url,
        headers: {
          'User-Agent': 'EchoXMusicPlayer/1.0 (Android)',
          Accept: 'application/json,text/html,text/plain,*/*',
        },
        connectTimeout: 9500,
        readTimeout: 9500,
        responseType: 'text',
      });
      if (nativeRes.status >= 200 && nativeRes.status < 300) {
        tracker.sawAnySuccessfulHttpResponse = true;
        if (typeof nativeRes.data === 'string') return nativeRes.data;
        if (nativeRes.data != null) return JSON.stringify(nativeRes.data);
        return null;
      }
      if (nativeRes.status >= 400 && nativeRes.status < 500 && nativeRes.status !== 429) {
        tracker.sawAnySuccessfulHttpResponse = true;
      }
      return null;
    } catch {
      tracker.sawNetworkError = true;
      return null;
    }
  }

  try {
    const proxyRes = await fetch(`/api/lyrics/proxy?url=${encodeURIComponent(url)}`);
    if (proxyRes.ok) {
      const payload = (await proxyRes.json()) as {
        ok: boolean;
        status: number;
        body?: string;
      };
      if (payload.ok && typeof payload.body === 'string') {
        tracker.sawAnySuccessfulHttpResponse = true;
        return payload.body;
      }
      if (payload.status >= 400 && payload.status < 500 && payload.status !== 429) {
        tracker.sawAnySuccessfulHttpResponse = true;
      }
      if (payload.status === 0) {
        tracker.sawNetworkError = true;
      }
      return null;
    }
  } catch {
    // Fallback to direct fetch for CORS-enabled endpoints
  }

  try {
    const res = await fetch(url);
    if (res.ok) {
      tracker.sawAnySuccessfulHttpResponse = true;
      return await res.text();
    }
    if (res.status >= 400 && res.status < 500 && res.status !== 429) {
      tracker.sawAnySuccessfulHttpResponse = true;
    }
    return null;
  } catch {
    tracker.sawNetworkError = true;
    return null;
  }
}

function encodeSegment(val: string): string {
  return encodeURIComponent(val.replace(/\//g, ' '));
}

async function fetchFromLrcLib(
  query: NormalizedTrackQuery,
  album: string,
  durationSec: number,
  tracker: ErrorTracker
): Promise<RemoteLyricsPayload | null> {
  if (query.cleanArtist && album && durationSec > 0) {
    const directUrl =
      `https://lrclib.net/api/get?track_name=${encodeURIComponent(query.cleanTitle)}` +
      `&artist_name=${encodeURIComponent(query.cleanArtist)}` +
      `&album_name=${encodeURIComponent(album)}` +
      `&duration=${durationSec}`;
    const body = await fetchUrl(directUrl, tracker);
    if (body) {
      try {
        const json = JSON.parse(body) as LrcLibItem;
        if (!json.instrumental) {
          const synced = json.syncedLyrics?.trim() || null;
          const parsedSynced = parseLrc(synced);
          const plainRaw = cleanFetchedLyricsText(json.plainLyrics || '');
          const plain = plainRaw || parsedSynced.map((l) => l.text).join('\n');
          if (plain || parsedSynced.length > 0) {
            return {
              plainLyrics: plain,
              rawSyncedLrc: parsedSynced.length > 0 ? synced : null,
              sourceName: 'LRCLIB',
            };
          }
        }
      } catch {
        // continue
      }
    }
  }

  const searchUrls = new Set<string>();
  if (query.cleanArtist) {
    searchUrls.add(
      `https://lrclib.net/api/search?track_name=${encodeURIComponent(query.cleanTitle)}&artist_name=${encodeURIComponent(query.cleanArtist)}`
    );
    if (query.primaryArtist !== query.cleanArtist) {
      searchUrls.add(
        `https://lrclib.net/api/search?track_name=${encodeURIComponent(query.cleanTitle)}&artist_name=${encodeURIComponent(query.primaryArtist)}`
      );
    }
    searchUrls.add(
      `https://lrclib.net/api/search?q=${encodeURIComponent(`${query.primaryArtist} ${query.cleanTitle}`)}`
    );
  } else {
    searchUrls.add(`https://lrclib.net/api/search?track_name=${encodeURIComponent(query.cleanTitle)}`);
    searchUrls.add(`https://lrclib.net/api/search?q=${encodeURIComponent(query.cleanTitle)}`);
  }

  if (query.rawCleanTitle !== query.cleanTitle) {
    const prefix = query.primaryArtist ? `${query.primaryArtist} ` : '';
    searchUrls.add(`https://lrclib.net/api/search?q=${encodeURIComponent(`${prefix}${query.rawCleanTitle}`)}`);
  }

  if (query.cleanArtist) {
    searchUrls.add(`https://lrclib.net/api/search?track_name=${encodeURIComponent(query.cleanTitle)}`);
  }

  let bestPlainFallback: RemoteLyricsPayload | null = null;
  for (const url of searchUrls) {
    const body = await fetchUrl(url, tracker);
    if (!body) continue;
    try {
      const arr = JSON.parse(body) as LrcLibItem[];
      if (!Array.isArray(arr)) continue;
      const ranked = pickBestLrcLibCandidate(
        arr,
        query.cleanTitle,
        query.cleanArtist,
        query.primaryArtist,
        durationSec
      );
      if (!ranked) continue;
      const payload: RemoteLyricsPayload = {
        plainLyrics: ranked.plainLyrics,
        rawSyncedLrc: ranked.rawSyncedLrc,
        sourceName: ranked.sourceName,
      };
      if (ranked.rawSyncedLrc) return payload;
      if (!bestPlainFallback) bestPlainFallback = payload;
    } catch {
      // ignore invalid JSON
    }
  }
  return bestPlainFallback;
}

async function fetchFromLyricsOvh(
  query: NormalizedTrackQuery,
  tracker: ErrorTracker
): Promise<RemoteLyricsPayload | null> {
  const artists = Array.from(new Set([query.primaryArtist, query.cleanArtist].filter(Boolean)));
  if (artists.length === 0) return null;
  const titles = Array.from(new Set([query.cleanTitle, query.rawCleanTitle].filter(Boolean)));

  for (const a of artists) {
    for (const t of titles) {
      const url = `https://api.lyrics.ovh/v1/${encodeSegment(a)}/${encodeSegment(t)}`;
      const body = await fetchUrl(url, tracker);
      if (!body) continue;
      try {
        const json = JSON.parse(body) as { lyrics?: string };
        const lyrics = cleanFetchedLyricsText(json.lyrics || '');
        if (lyrics) {
          const parsedLrc = parseLrc(lyrics);
          return parsedLrc.length > 0
            ? {
                plainLyrics: parsedLrc.map((l) => l.text).join('\n'),
                rawSyncedLrc: lyrics,
                sourceName: 'Lyrics.ovh',
              }
            : { plainLyrics: lyrics, rawSyncedLrc: null, sourceName: 'Lyrics.ovh' };
        }
      } catch {
        // ignore
      }
    }
  }
  return null;
}

async function fetchFromLyrist(
  query: NormalizedTrackQuery,
  tracker: ErrorTracker
): Promise<RemoteLyricsPayload | null> {
  const artists = Array.from(
    new Set(
      [query.primaryArtist, query.cleanArtist, ''].filter((v) => Boolean(v) || !query.cleanArtist)
    )
  );
  const titlePath = encodeSegment(query.cleanTitle);
  for (const a of artists) {
    const artistPath = a ? `/${encodeSegment(a)}` : '';
    const url = `https://lyrist.vercel.app/api/${titlePath}${artistPath}`;
    const body = await fetchUrl(url, tracker);
    if (!body) continue;
    try {
      const json = JSON.parse(body) as { lyrics?: string };
      const lyrics = cleanFetchedLyricsText(json.lyrics || '');
      if (lyrics) {
        const parsedLrc = parseLrc(lyrics);
        return parsedLrc.length > 0
          ? {
              plainLyrics: parsedLrc.map((l) => l.text).join('\n'),
              rawSyncedLrc: lyrics,
              sourceName: 'Lyrist',
            }
          : { plainLyrics: lyrics, rawSyncedLrc: null, sourceName: 'Lyrist' };
      }
    } catch {
      // ignore
    }
  }
  return null;
}

function htmlFragmentToText(fragment: string): string {
  return fragment
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<\/p>/gi, '\n')
    .replace(/<[^>]+>/g, '')
    .replace(/&nbsp;/g, ' ')
    .trim();
}

async function fetchFromGenius(
  query: NormalizedTrackQuery,
  tracker: ErrorTracker
): Promise<RemoteLyricsPayload | null> {
  const searchTerm = [query.primaryArtist, query.cleanTitle].filter(Boolean).join(' ');
  if (!searchTerm) return null;

  const searchUrl = `https://genius.com/api/search/multi?per_page=5&q=${encodeURIComponent(searchTerm)}`;
  const searchBody = await fetchUrl(searchUrl, tracker);
  if (!searchBody) return null;

  let songUrl: string | null = null;
  try {
    const root = JSON.parse(searchBody) as {
      response?: {
        sections?: Array<{
          type?: string;
          hits?: Array<{
            result?: {
              url?: string;
              title?: string;
              primary_artist?: { name?: string };
            };
          }>;
        }>;
      };
    };
    const sections = root.response?.sections || [];
    const normTitle = normalizeForComparison(query.cleanTitle);
    const normArtist = normalizeForComparison(query.primaryArtist);

    for (const sec of sections) {
      if (sec.type !== 'song' || !sec.hits) continue;
      let fallback: string | null = null;
      for (const hit of sec.hits) {
        const res = hit.result;
        const url = res?.url?.trim() || '';
        if (!url.startsWith('https://genius.com/')) continue;
        if (!fallback) fallback = url;

        const hitTitle = normalizeForComparison(cleanTrackTitle(res?.title || ''));
        const hitArtist = normalizeForComparison(res?.primary_artist?.name || '');
        const titleOk =
          hitTitle.includes(normTitle) ||
          normTitle.includes(hitTitle) ||
          tokenOverlapRatio(hitTitle, normTitle) >= 0.5;
        const artistOk =
          !normArtist ||
          hitArtist.includes(normArtist) ||
          normArtist.includes(hitArtist) ||
          tokenOverlapRatio(hitArtist, normArtist) >= 0.5;
        if (titleOk && artistOk) {
          songUrl = url;
          break;
        }
      }
      if (!songUrl && fallback) songUrl = fallback;
      if (songUrl) break;
    }
  } catch {
    return null;
  }

  if (!songUrl) return null;
  const html = await fetchUrl(songUrl, tracker);
  if (!html) return null;

  const containerRegex =
    /<div[^>]*data-lyrics-container="true"[^>]*>([\s\S]*?)<\/div>(?=\s*<div|\s*<\/div|\s*<script)/gi;
  const matches = Array.from(html.matchAll(containerRegex));
  if (matches.length === 0) return null;
  const joined = matches.map((m) => htmlFragmentToText(m[1])).join('\n');
  const extracted = cleanFetchedLyricsText(joined);
  if (!extracted) return null;
  return { plainLyrics: extracted, rawSyncedLrc: null, sourceName: 'Genius' };
}

async function fetchFromAzLyrics(
  query: NormalizedTrackQuery,
  tracker: ErrorTracker
): Promise<RemoteLyricsPayload | null> {
  if (!query.primaryArtist || !query.cleanTitle) return null;
  const artistSlug = query.primaryArtist.replace(/^the\s+/i, '').toLowerCase().replace(/[^a-z0-9]/g, '');
  const titleSlug = query.cleanTitle.toLowerCase().replace(/[^a-z0-9]/g, '');
  if (!artistSlug || !titleSlug) return null;

  const url = `https://www.azlyrics.com/lyrics/${artistSlug}/${titleSlug}.html`;
  const html = await fetchUrl(url, tracker);
  if (!html) return null;

  const markerRegex =
    /<!-- Usage of azlyrics\.com content by any third-party lyrics provider is prohibited by our licensing agreement\. Sorry about that\. -->\s*([\s\S]*?)<\/div>/i;
  const rawBlock = markerRegex.exec(html)?.[1];
  if (!rawBlock) return null;
  const cleaned = cleanFetchedLyricsText(htmlFragmentToText(rawBlock));
  if (cleaned.length < 25) return null;
  return { plainLyrics: cleaned, rawSyncedLrc: null, sourceName: 'AZLyrics' };
}

export async function getCachedLyrics(title: string, artist: string): Promise<LyricsContent | null> {
  const normalized = normalizeTrackQuery(title, artist);
  const keysToCheck = Array.from(
    new Set([
      buildLyricsTrackKey(title, artist),
      buildLyricsTrackKey(normalized.cleanTitle, normalized.cleanArtist),
      buildLyricsTrackKey(normalized.cleanTitle, normalized.primaryArtist),
    ])
  ).filter((k) => k && !k.startsWith('::'));

  for (const key of keysToCheck) {
    const rec = await getLyricsFromDb(key);
    if (rec) {
      return {
        trackKey: rec.trackKey,
        title: rec.title,
        artist: rec.artist,
        plainLyrics: rec.plainLyrics,
        syncedLines: parseLrc(rec.syncedLrc),
        sourceName: rec.sourceName,
        fromCache: true,
      };
    }
  }
  return null;
}

export async function saveCustomLyrics(
  title: string,
  artist: string,
  rawText: string,
  sourceName = 'Manual'
): Promise<LyricsContent> {
  const key = buildLyricsTrackKey(title, artist);
  const cleanedRaw = cleanFetchedLyricsText(rawText);
  const parsedLrc = parseLrc(cleanedRaw);
  const syncedLrc = parsedLrc.length > 0 ? cleanedRaw : null;
  const plain = parsedLrc.length > 0 ? parsedLrc.map((l) => l.text).join('\n') : cleanedRaw;

  await upsertLyricsInDb({
    trackKey: key,
    title: title.trim(),
    artist: artist.trim(),
    plainLyrics: plain,
    syncedLrc,
    sourceName,
    updatedAtMs: Date.now(),
  });

  return {
    trackKey: key,
    title: title.trim(),
    artist: artist.trim(),
    plainLyrics: plain,
    syncedLines: parsedLrc,
    sourceName,
    fromCache: false,
  };
}

export async function clearCachedLyrics(title: string, artist: string): Promise<void> {
  const normalized = normalizeTrackQuery(title, artist);
  await deleteLyricsFromDb(buildLyricsTrackKey(title, artist));
  if (normalized.cleanTitle) {
    await deleteLyricsFromDb(buildLyricsTrackKey(normalized.cleanTitle, normalized.cleanArtist));
    await deleteLyricsFromDb(buildLyricsTrackKey(normalized.cleanTitle, normalized.primaryArtist));
  }
}

export async function clearAllCachedLyrics(): Promise<void> {
  await clearAllLyricsInDb();
}

export async function getCachedLyricsCount(): Promise<number> {
  return countLyricsInDb();
}

export async function fetchLyricsOnline(params: {
  title: string;
  artist: string;
  album?: string;
  durationSec?: number;
  source?: LyricsSource;
}): Promise<{ ok: true; content: LyricsContent } | { ok: false; error: string }> {
  const { title, artist, album = '', durationSec = 0, source = LyricsSource.AUTO } = params;
  const normalized = normalizeTrackQuery(title, artist);
  if (!normalized.cleanTitle) {
    return { ok: false, error: 'Enter a song title to fetch lyrics.' };
  }

  const cleanAlbum = UNKNOWN_ALBUM_VALUES.has(album.trim().toLowerCase()) ? '' : album.trim();
  const sourcesToTry: LyricsSource[] =
    source === LyricsSource.AUTO
      ? [
          LyricsSource.LRCLIB,
          LyricsSource.LYRICS_OVH,
          LyricsSource.LYRIST,
          LyricsSource.GENIUS,
          LyricsSource.AZLYRICS,
        ]
      : [source];

  const tracker: ErrorTracker = {
    sawAnySuccessfulHttpResponse: false,
    sawNetworkError: false,
  };

  for (const candidate of sourcesToTry) {
    let fetched: RemoteLyricsPayload | null = null;
    if (candidate === LyricsSource.LRCLIB) {
      fetched = await fetchFromLrcLib(normalized, cleanAlbum, durationSec, tracker);
    } else if (candidate === LyricsSource.GENIUS) {
      fetched = await fetchFromGenius(normalized, tracker);
    } else if (candidate === LyricsSource.AZLYRICS) {
      fetched = await fetchFromAzLyrics(normalized, tracker);
    } else if (candidate === LyricsSource.LYRICS_OVH) {
      fetched = await fetchFromLyricsOvh(normalized, tracker);
    } else if (candidate === LyricsSource.LYRIST) {
      fetched = await fetchFromLyrist(normalized, tracker);
    }

    if (fetched) {
      const trackKey = buildLyricsTrackKey(title, artist);
      const record = {
        trackKey,
        title: title.trim(),
        artist: artist.trim(),
        plainLyrics: fetched.plainLyrics,
        syncedLrc: fetched.rawSyncedLrc,
        sourceName: fetched.sourceName,
        updatedAtMs: Date.now(),
      };
      await upsertLyricsInDb(record);

      const normalizedKey = buildLyricsTrackKey(normalized.cleanTitle, normalized.primaryArtist);
      if (normalizedKey !== trackKey) {
        await upsertLyricsInDb({ ...record, trackKey: normalizedKey });
      }

      return {
        ok: true,
        content: {
          trackKey,
          title: record.title,
          artist: record.artist,
          plainLyrics: fetched.plainLyrics,
          syncedLines: parseLrc(fetched.rawSyncedLrc),
          sourceName: fetched.sourceName,
          fromCache: false,
        },
      };
    }
  }

  const errorMessage =
    tracker.sawNetworkError && !tracker.sawAnySuccessfulHttpResponse
      ? 'Unable to reach lyrics services. Check your internet connection and try again.'
      : normalized.cleanArtist
      ? `No lyrics found for "${normalized.cleanTitle}" by ${normalized.cleanArtist}.`
      : `No lyrics found for "${normalized.cleanTitle}".`;

  return { ok: false, error: errorMessage };
}

export function resolveCurrentLyricLine(
  lyricsContent: LyricsContent | null,
  queryTitle: string,
  songTitle: string,
  positionMs: number
): string | null {
  if (!lyricsContent) return null;
  const titleMatches =
    !queryTitle.trim() ||
    queryTitle.trim().toLowerCase() === songTitle.trim().toLowerCase() ||
    lyricsContent.title.trim().toLowerCase() === songTitle.trim().toLowerCase();
  if (!titleMatches) return null;

  const synced = lyricsContent.syncedLines;
  if (synced.length > 0) {
    let active = synced.find((l) => l.text.trim().length > 0) || null;
    for (const line of synced) {
      if (line.timeMs <= positionMs + 250 && line.text.trim().length > 0) {
        active = line;
      }
    }
    return active?.text.trim() || null;
  }

  const firstPlain = lyricsContent.plainLyrics
    .split(/\r?\n/)
    .map((l) => l.trim())
    .find(Boolean);
  return firstPlain || null;
}
