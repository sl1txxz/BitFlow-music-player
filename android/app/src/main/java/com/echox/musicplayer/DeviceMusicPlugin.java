package com.echox.musicplayer;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Size;

import androidx.core.content.ContextCompat;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@CapacitorPlugin(
    name = "DeviceMusic",
    permissions = {
        @Permission(
            alias = "mediaAudio",
            strings = { Manifest.permission.READ_MEDIA_AUDIO }
        ),
        @Permission(
            alias = "legacyStorage",
            strings = { Manifest.permission.READ_EXTERNAL_STORAGE }
        )
    }
)
public class DeviceMusicPlugin extends Plugin {

    private static final Uri ALBUM_ART_URI = Uri.parse("content://media/external/audio/albumart");
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void handleOnDestroy() {
        super.handleOnDestroy();
        executor.shutdownNow();
    }

    private String getRequiredPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_AUDIO;
        }
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private String getRequiredAlias() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return "mediaAudio";
        }
        return "legacyStorage";
    }

    private boolean hasAudioPermission() {
        return ContextCompat.checkSelfPermission(getContext(), getRequiredPermission())
            == PackageManager.PERMISSION_GRANTED;
    }

    @PluginMethod
    public void checkPermission(PluginCall call) {
        JSObject result = new JSObject();
        result.put("granted", hasAudioPermission());
        result.put("sdkInt", Build.VERSION.SDK_INT);
        result.put("permission", getRequiredPermission());
        call.resolve(result);
    }

    @PluginMethod
    public void requestPermission(PluginCall call) {
        if (hasAudioPermission()) {
            JSObject result = new JSObject();
            result.put("granted", true);
            result.put("sdkInt", Build.VERSION.SDK_INT);
            result.put("permission", getRequiredPermission());
            call.resolve(result);
            return;
        }
        requestPermissionForAlias(getRequiredAlias(), call, "audioPermissionCallback");
    }

    @PermissionCallback
    private void audioPermissionCallback(PluginCall call) {
        JSObject result = new JSObject();
        result.put("granted", hasAudioPermission());
        result.put("sdkInt", Build.VERSION.SDK_INT);
        result.put("permission", getRequiredPermission());
        call.resolve(result);
    }

    @PluginMethod
    public void scanSongs(PluginCall call) {
        if (!hasAudioPermission()) {
            call.reject("Audio permission not granted", "PERMISSION_DENIED");
            return;
        }

        executor.execute(() -> {
            JSArray songs = new JSArray();
            ContentResolver resolver = getContext().getContentResolver();
            Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

            boolean hasBucketCol = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
            String[] projection = hasBucketCol
                ? new String[] {
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.ALBUM_ID,
                    MediaStore.Audio.Media.COMPOSER,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.YEAR,
                    MediaStore.Audio.Media.TRACK,
                    MediaStore.Audio.Media.DATE_ADDED,
                    MediaStore.Audio.Media.DATE_MODIFIED,
                    MediaStore.Audio.Media.MIME_TYPE,
                    MediaStore.Audio.Media.SIZE,
                    MediaStore.Audio.Media.DISPLAY_NAME,
                    MediaStore.Audio.Media.DATA,
                    MediaStore.Audio.Media.BUCKET_DISPLAY_NAME
                }
                : new String[] {
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.ALBUM_ID,
                    MediaStore.Audio.Media.COMPOSER,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.YEAR,
                    MediaStore.Audio.Media.TRACK,
                    MediaStore.Audio.Media.DATE_ADDED,
                    MediaStore.Audio.Media.DATE_MODIFIED,
                    MediaStore.Audio.Media.MIME_TYPE,
                    MediaStore.Audio.Media.SIZE,
                    MediaStore.Audio.Media.DISPLAY_NAME,
                    MediaStore.Audio.Media.DATA
                };

            String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
            String sortOrder = MediaStore.Audio.Media.DATE_ADDED + " DESC";

            try (Cursor cursor = resolver.query(collection, projection, selection, null, sortOrder)) {
                if (cursor != null) {
                    int idCol = cursor.getColumnIndex(MediaStore.Audio.Media._ID);
                    int titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE);
                    int artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST);
                    int albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM);
                    int albumIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID);
                    int composerCol = cursor.getColumnIndex(MediaStore.Audio.Media.COMPOSER);
                    int durationCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION);
                    int yearCol = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR);
                    int trackCol = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK);
                    int dateAddedCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED);
                    int dateModCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED);
                    int mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE);
                    int sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE);
                    int displayNameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME);
                    int dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
                    int bucketCol = hasBucketCol
                        ? cursor.getColumnIndex(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME)
                        : -1;

                    while (cursor.moveToNext()) {
                        if (idCol < 0) continue;
                        long id = cursor.getLong(idCol);
                        long size = sizeCol >= 0 ? cursor.getLong(sizeCol) : 0L;
                        long duration = durationCol >= 0 ? cursor.getLong(durationCol) : 0L;
                        String filePath = dataCol >= 0 ? cursor.getString(dataCol) : null;
                        String displayName = displayNameCol >= 0 ? cursor.getString(displayNameCol) : "";

                        // Skip empty / unplayable stub entries
                        if (size <= 0 && duration <= 0) continue;

                        String rawTitle = titleCol >= 0 ? cursor.getString(titleCol) : null;
                        String rawArtist = artistCol >= 0 ? cursor.getString(artistCol) : null;
                        String rawAlbum = albumCol >= 0 ? cursor.getString(albumCol) : null;
                        long albumId = albumIdCol >= 0 ? cursor.getLong(albumIdCol) : 0L;
                        String composer = composerCol >= 0 ? cursor.getString(composerCol) : null;
                        int year = yearCol >= 0 ? cursor.getInt(yearCol) : 0;
                        int rawTrack = trackCol >= 0 ? cursor.getInt(trackCol) : 0;
                        long dateAddedSec = dateAddedCol >= 0 ? cursor.getLong(dateAddedCol) : 0L;
                        long dateModSec = dateModCol >= 0 ? cursor.getLong(dateModCol) : 0L;
                        String mimeType = mimeCol >= 0 ? cursor.getString(mimeCol) : "audio/mpeg";
                        String bucketName = bucketCol >= 0 ? cursor.getString(bucketCol) : null;

                        String contentUri = ContentUris.withAppendedId(collection, id).toString();
                        String artUri = albumId > 0
                            ? ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString()
                            : null;

                        String folderPath = "";
                        if (filePath != null && !filePath.isEmpty()) {
                            File parent = new File(filePath).getParentFile();
                            if (parent != null) {
                                folderPath = parent.getAbsolutePath();
                            }
                        }
                        if (folderPath.isEmpty() && bucketName != null) {
                            folderPath = bucketName;
                        }

                        // MediaStore encodes disc in thousands place (e.g., 1003 = disc 1 track 3)
                        int trackNumber = rawTrack >= 1000 ? rawTrack % 1000 : rawTrack;

                        JSObject item = new JSObject();
                        item.put("mediaStoreId", id);
                        item.put("title", rawTitle != null ? rawTitle : "");
                        item.put("artist", rawArtist != null ? rawArtist : "");
                        item.put("album", rawAlbum != null ? rawAlbum : "");
                        item.put("albumId", albumId);
                        item.put("composer", composer != null ? composer : "");
                        item.put("durationMs", duration);
                        if (year > 0) {
                            item.put("year", year);
                        } else {
                            item.put("year", JSObject.NULL);
                        }
                        if (trackNumber > 0) {
                            item.put("trackNumber", trackNumber);
                        } else {
                            item.put("trackNumber", JSObject.NULL);
                        }
                        item.put("dateAddedMs", dateAddedSec > 0 ? dateAddedSec * 1000L : System.currentTimeMillis());
                        item.put("dateModifiedMs", dateModSec > 0 ? dateModSec * 1000L : 0L);
                        item.put("mimeType", mimeType != null ? mimeType : "audio/mpeg");
                        item.put("sizeBytes", size);
                        item.put("fileName", displayName != null ? displayName : "");
                        item.put("filePath", filePath);
                        item.put("folderPath", folderPath);
                        item.put("contentUri", contentUri);
                        item.put("artUri", artUri);
                        songs.put(item);
                    }
                }

                JSObject result = new JSObject();
                result.put("songs", songs);
                result.put("count", songs.length());
                call.resolve(result);
            } catch (SecurityException se) {
                call.reject("Permission denied while reading device audio", "PERMISSION_DENIED", se);
            } catch (Exception e) {
                call.reject("Failed to scan device music: " + e.getMessage(), "SCAN_FAILED", e);
            }
        });
    }

    @PluginMethod
    public void getAlbumArt(PluginCall call) {
        if (!hasAudioPermission()) {
            call.resolve(new JSObject().put("dataUrl", JSObject.NULL));
            return;
        }

        Long rawAlbumId = call.getLong("albumId", 0L);
        Long rawSongId = call.getLong("songId", 0L);
        String rawFilePath = call.getString("filePath", null);
        Integer rawSize = call.getInt("size", 480);

        final long albumId = rawAlbumId != null ? rawAlbumId : 0L;
        final long providedSongId = rawSongId != null ? rawSongId : 0L;
        final String providedFilePath = rawFilePath != null && !rawFilePath.trim().isEmpty()
            ? rawFilePath.trim()
            : null;
        final int requestedSize = Math.max(96, Math.min(800, rawSize != null ? rawSize : 480));

        executor.execute(() -> {
            Bitmap bitmap = null;
            ContentResolver resolver = getContext().getContentResolver();

            long songId = providedSongId;
            String filePath = providedFilePath;

            // 0. If caller only provided albumId, look up a real songId + filePath inside MediaStore
            if (songId <= 0 && albumId > 0) {
                String[] lookupCols = new String[] {
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.DATA
                };
                String where = MediaStore.Audio.Media.ALBUM_ID + " = ?";
                String[] args = new String[] { String.valueOf(albumId) };
                try (Cursor cursor = resolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    lookupCols,
                    where,
                    args,
                    null
                )) {
                    if (cursor != null && cursor.moveToFirst()) {
                        int idIdx = cursor.getColumnIndex(MediaStore.Audio.Media._ID);
                        int dataIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
                        if (idIdx >= 0) songId = cursor.getLong(idIdx);
                        if (filePath == null && dataIdx >= 0) filePath = cursor.getString(dataIdx);
                    }
                } catch (Exception ignored) {}
            }

            // 1. Embedded picture from songUri (crispest artwork on Android 10-15)
            if (bitmap == null && songId > 0) {
                MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                try {
                    Uri songUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId);
                    mmr.setDataSource(getContext(), songUri);
                    byte[] embedded = mmr.getEmbeddedPicture();
                    if (embedded != null && embedded.length > 0) {
                        bitmap = decodeSampledBytes(embedded, requestedSize);
                    }
                } catch (Exception ignored) {
                } finally {
                    try {
                        mmr.release();
                    } catch (Exception ignored) {}
                }
            }

            // 2. Embedded picture directly from filesystem path (OEM fallback)
            if (bitmap == null && filePath != null) {
                File f = new File(filePath);
                if (f.exists() && f.canRead()) {
                    MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                    try {
                        mmr.setDataSource(filePath);
                        byte[] embedded = mmr.getEmbeddedPicture();
                        if (embedded != null && embedded.length > 0) {
                            bitmap = decodeSampledBytes(embedded, requestedSize);
                        }
                    } catch (Exception ignored) {
                    } finally {
                        try {
                            mmr.release();
                        } catch (Exception ignored) {}
                    }
                }
            }

            // 3. Android 10+ MediaStore thumbnail loader (works reliably under scoped storage)
            if (bitmap == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && songId > 0) {
                try {
                    Uri songUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId);
                    bitmap = resolver.loadThumbnail(songUri, new Size(requestedSize, requestedSize), null);
                } catch (Exception ignored) {}
            }

            // 4. Classic albumart content URI fallback
            if (bitmap == null && albumId > 0) {
                Uri artUri = ContentUris.withAppendedId(ALBUM_ART_URI, albumId);
                try (InputStream is = resolver.openInputStream(artUri)) {
                    if (is != null) {
                        bitmap = decodeSampledBitmap(is, requestedSize);
                    }
                } catch (Exception ignored) {}
            }

            if (bitmap == null) {
                call.resolve(new JSObject().put("dataUrl", JSObject.NULL));
                return;
            }

            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
                String encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
                bitmap.recycle();
                call.resolve(new JSObject().put("dataUrl", "data:image/jpeg;base64," + encoded));
            } catch (Exception e) {
                try {
                    bitmap.recycle();
                } catch (Exception ignored) {}
                call.resolve(new JSObject().put("dataUrl", JSObject.NULL));
            }
        });
    }

    private Bitmap decodeSampledBitmap(InputStream is, int maxSize) {
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int n;
            while ((n = is.read(chunk)) != -1) {
                buffer.write(chunk, 0, n);
            }
            return decodeSampledBytes(buffer.toByteArray(), maxSize);
        } catch (Exception ignored) {
            return null;
        }
    }

    private Bitmap decodeSampledBytes(byte[] bytes, int maxSize) {
        if (bytes == null || bytes.length == 0) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);

        int sampleSize = 1;
        while ((bounds.outHeight / sampleSize) > maxSize * 2
            || (bounds.outWidth / sampleSize) > maxSize * 2) {
            sampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        Bitmap decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (decoded == null) return null;

        int maxDim = Math.max(decoded.getWidth(), decoded.getHeight());
        if (maxDim > maxSize) {
            float scale = (float) maxSize / (float) maxDim;
            int targetW = Math.max(1, Math.round(decoded.getWidth() * scale));
            int targetH = Math.max(1, Math.round(decoded.getHeight() * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true);
            if (scaled != decoded) {
                decoded.recycle();
            }
            return scaled;
        }
        return decoded;
    }
}
