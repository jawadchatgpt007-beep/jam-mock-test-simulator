package com.jammock.simulator;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Lightweight read-only ContentProvider that exposes temporary PDF/result files
 * from app cacheDir/shared/ to the Android system share sheet without external dependencies.
 */
public class PdfShareProvider extends ContentProvider {
    public static final String AUTHORITY = "com.jammock.simulator.share";

    private File resolveSharedFile(Uri uri) throws FileNotFoundException {
        Context ctx = getContext();
        if (ctx == null || uri == null) throw new FileNotFoundException("Invalid URI");
        String seg = uri.getLastPathSegment();
        if (seg == null || seg.isEmpty()) throw new FileNotFoundException("Missing file name");
        // Strictly restrict to a single safe filename inside cacheDir/shared
        String safe = new File(seg).getName().replaceAll("[^A-Za-z0-9._()\\- ]", "_");
        if (safe.isEmpty() || safe.equals(".") || safe.equals("..")) {
            throw new FileNotFoundException("Invalid file name");
        }
        File dir = new File(ctx.getCacheDir(), "shared");
        File file = new File(dir, safe);
        try {
            String dirCanon = dir.getCanonicalPath() + File.separator;
            String fileCanon = file.getCanonicalPath();
            if (!fileCanon.startsWith(dirCanon) || !file.isFile()) {
                throw new FileNotFoundException("File not found");
            }
        } catch (IOException e) {
            throw new FileNotFoundException("File inaccessible");
        }
        return file;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File file = resolveSharedFile(uri);
            String[] cols = (projection != null && projection.length > 0)
                    ? projection
                    : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor cursor = new MatrixCursor(cols, 1);
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) {
                    row[i] = file.getName();
                } else if (OpenableColumns.SIZE.equals(cols[i])) {
                    row[i] = file.length();
                }
            }
            cursor.addRow(row);
            return cursor;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    @Override
    public String getType(Uri uri) {
        String seg = uri != null ? uri.getLastPathSegment() : null;
        if (seg != null && seg.toLowerCase(java.util.Locale.US).endsWith(".pdf")) {
            return "application/pdf";
        }
        return "application/octet-stream";
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = resolveSharedFile(uri);
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
