package com.dexterous.flutterlocalnotifications.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.util.Log;
import java.io.IOException;
import java.util.Objects;
import androidx.annotation.Keep;

import com.dexterous.flutterlocalnotifications.models.ImageShape;


@Keep
public class BitmapUtils {

    private static final String TAG = "BitmapUtils";

    /**
     * {@link BitmapFactory#decodeFile} applying the EXIF orientation of the file: a camera photo
     * stores its pixels as captured and the rotation in EXIF, which BitmapFactory ignores (the
     * picture would be shown rotated / mirrored). {@code null} when the file cannot be decoded.
     */
    public static Bitmap decodeFile(String path) {
        Bitmap bitmap = BitmapFactory.decodeFile(path);
        if (bitmap == null) {
            return null;
        }
        return applyExifOrientation(bitmap, path);
    }

    /**
     * {@code bitmap}, decoded from the file at {@code path}, turned upright according to the
     * EXIF orientation of that file. Returned as is without (or with an unreadable) orientation.
     */
    public static Bitmap applyExifOrientation(Bitmap bitmap, String path) {
        int orientation;
        try {
            orientation =
                new ExifInterface(path)
                    .getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (IOException e) {
            Log.w(TAG, "Cannot read EXIF orientation of " + path, e);
            return bitmap;
        }
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.setScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.setRotate(180);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.setScale(1, -1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.setRotate(90);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(-90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.setRotate(-90);
                break;
            default:
                return bitmap;
        }
        Bitmap oriented =
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (oriented != bitmap) {
            bitmap.recycle();
        }
        return oriented;
    }

    public static Bitmap createShapedBitmap(Bitmap bitmap, ImageShape imageShape) {
        if(imageShape == ImageShape.Rounded) {
            return createRoundedBitmap(bitmap);
        }
        if(imageShape == ImageShape.Circular) {
            return createCircularBitmap(bitmap);
        }
        return bitmap;
    }

    public static Bitmap createCircularBitmap(Bitmap bitmap) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        float radius = size / 2f;
        canvas.drawCircle(radius, radius, radius, paint);

        paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, -(bitmap.getWidth() - size) / 2f, -(bitmap.getHeight() - size) / 2f, paint);

        return output;
    }

    public static Bitmap createRoundedBitmap(Bitmap bitmap) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());

        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(android.graphics.Color.WHITE);

        RectF rect = new RectF(0, 0, size, size);
        Path path = new Path();
        path.addRoundRect(rect, size * 0.2f, size * 0.2f, Path.Direction.CW);
        canvas.drawPath(path, paint);

        paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
        float left = -(bitmap.getWidth() - size) / 2f;
        float top = -(bitmap.getHeight() - size) / 2f;
        canvas.drawBitmap(bitmap, left, top, paint);

        return output;
    }

}
