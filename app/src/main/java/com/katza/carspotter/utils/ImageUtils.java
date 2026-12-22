package com.katza.carspotter.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.util.Base64;

import androidx.exifinterface.media.ExifInterface;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ImageUtils {

    public static String bitmapToBase64(Bitmap bitmap, int maxEdgePx, int quality) {
        if (bitmap == null) {
            return null;
        }
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, maxEdgePx, maxEdgePx, true);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out);
        byte[] bytes = out.toByteArray();
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    public static Bitmap base64ToBitmap(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return null;
        }
        byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    public static Bitmap decodeAndRotateBitmap(Context context, Uri uri) {
        if (context == null || uri == null) return null;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            Bitmap decoded = BitmapFactory.decodeStream(in);
            if (decoded == null) return null;

            try (InputStream exifIn = context.getContentResolver().openInputStream(uri)) {
                if (exifIn == null) return decoded;
                ExifInterface exif = new ExifInterface(exifIn);
                int orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                );
                int degrees = 0;
                if (orientation == ExifInterface.ORIENTATION_ROTATE_90) degrees = 90;
                else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) degrees = 180;
                else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) degrees = 270;

                if (degrees == 0) return decoded;
                Matrix matrix = new Matrix();
                matrix.postRotate(degrees);
                Bitmap rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.getWidth(), decoded.getHeight(), matrix, true);
                if (rotated != decoded) decoded.recycle();
                return rotated;
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static Bitmap cropToSquare(Bitmap bitmap) {
        if (bitmap == null) return null;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int newEdge = Math.min(width, height);

        int xOffset = (width - newEdge) / 2;
        int yOffset = (height - newEdge) / 2;

        return Bitmap.createBitmap(bitmap, xOffset, yOffset, newEdge, newEdge);
    }
}