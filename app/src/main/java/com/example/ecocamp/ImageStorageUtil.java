package com.example.ecocamp;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class to save images to the app's private storage directory.
 * This avoids SecurityException when loading images because the app has
 * unrestricted access to its own storage, regardless of permission grants.
 */
public class ImageStorageUtil {

    private static final String TAG = "ImageStorageUtil";

    /**
     * Copy an image from a content URI to the app's private storage directory.
     * 
     * @param context The application context
     * @param sourceUri The content URI of the image to copy
     * @param subfolder Optional subfolder name (e.g., "campings", "dashboard", "album")
     * @return The file path string for the saved image, or null if copy failed
     */
    public static String saveImageToAppStorage(Context context, Uri sourceUri, String subfolder) {
        if (sourceUri == null) {
            Log.w(TAG, "sourceUri is null");
            return null;
        }

        try {
            // Create target directory
            File pictureDir = context.getExternalFilesDir("Pictures");
            if (subfolder != null && !subfolder.isEmpty()) {
                pictureDir = new File(pictureDir, subfolder);
            }

            if (pictureDir != null && !pictureDir.exists()) {
                pictureDir.mkdirs();
            }

            // Generate unique filename with timestamp
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String fileName = "IMG_" + timeStamp + ".jpg";
            File targetFile = new File(pictureDir, fileName);

            // Copy file from source URI to target
            InputStream inputStream = context.getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) {
                Log.e(TAG, "Failed to open input stream from URI: " + sourceUri);
                return null;
            }

            FileOutputStream outputStream = new FileOutputStream(targetFile);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            inputStream.close();

            Log.d(TAG, "Image saved to: " + targetFile.getAbsolutePath());
            return targetFile.getAbsolutePath();

        } catch (Exception e) {
            Log.e(TAG, "Failed to save image", e);
            return null;
        }
    }

    /**
     * Copy a video from a content URI to the app's private storage directory.
     *
     * @param context The application context
     * @param sourceUri The content URI of the video to copy
     * @param subfolder Optional subfolder name (e.g., "videos")
     * @return The file path string for the saved video, or null if copy failed
     */
    public static String saveVideoToAppStorage(Context context, Uri sourceUri, String subfolder) {
        if (sourceUri == null) {
            Log.w(TAG, "sourceUri is null");
            return null;
        }

        try {
            // Create target directory (Movies instead of Pictures)
            File videoDir = context.getExternalFilesDir("Movies");
            if (subfolder != null && !subfolder.isEmpty()) {
                videoDir = new File(videoDir, subfolder);
            }

            if (videoDir != null && !videoDir.exists()) {
                videoDir.mkdirs();
            }

            // Generate unique filename with timestamp
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String fileName = "VID_" + timeStamp + ".mp4"; // Assuming MP4 for simplicity, or could extract extension
            File targetFile = new File(videoDir, fileName);

            // Copy file from source URI to target
            InputStream inputStream = context.getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) {
                Log.e(TAG, "Failed to open input stream from URI: " + sourceUri);
                return null;
            }

            FileOutputStream outputStream = new FileOutputStream(targetFile);
            byte[] buffer = new byte[4096]; // Larger buffer for video
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            inputStream.close();

            Log.d(TAG, "Video saved to: " + targetFile.getAbsolutePath());
            return targetFile.getAbsolutePath();

        } catch (Exception e) {
            Log.e(TAG, "Failed to save video", e);
            return null;
        }
    }

    /**
     * Delete an image file from app storage.
     * 
     * @param filePath The absolute file path to delete
     * @return true if file was deleted successfully
     */
    public static boolean deleteImage(String filePath) {
        if (filePath == null) {
            return false;
        }
        try {
            File file = new File(filePath);
            if (file.exists()) {
                boolean deleted = file.delete();
                Log.d(TAG, "File delete result: " + deleted + " for " + filePath);
                return deleted;
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Failed to delete image", e);
            return false;
        }
    }
}
