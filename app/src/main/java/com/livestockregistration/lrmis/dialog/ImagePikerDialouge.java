package com.livestockregistration.lrmis.dialog;


import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.livestockregistration.lrmis.R;

import java.io.File;

public class ImagePikerDialouge {

    /**
     * Request code for launching the camera to capture a photo.
     */
    public static int CAMERA_REQUEST_CODE = 101;
    public static int GALLERY_REQUEST_CODE = 102;
    AlertDialog dialog;
    public static Uri cameraImageUri;
    /**
     * Utility class for displaying an image picker dialog that allows the user to choose
     * between capturing a photo using the camera or selecting an image from the gallery.
     *
     * @param activity The [Activity] context where the dialog will be displayed.
     */
    public ImagePikerDialouge(Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater layoutInflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View customLayout = layoutInflater.inflate(R.layout.item_dialouge_imagepicker, null);
        builder.setView(customLayout);

        LinearLayout Camara = customLayout.findViewById(R.id.Camara);
        LinearLayout Gallary = customLayout.findViewById(R.id.Gallary);

        dialog = builder.create();

        Camara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    File imageFile = new File(activity.getExternalFilesDir(
                            android.os.Environment.DIRECTORY_PICTURES),
                            System.currentTimeMillis() + ".jpg");

                    Uri photoUri = FileProvider.getUriForFile(
                            activity,
                            activity.getPackageName() + ".provider",
                            imageFile
                    );
                    ImagePikerDialouge.cameraImageUri = photoUri;

                    Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);

                    cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                    if (cameraIntent.resolveActivity(activity.getPackageManager()) != null) {
                        activity.startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
                    }

                    dialog.dismiss();


//                    Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//                    if (cameraIntent.resolveActivity(activity.getPackageManager()) != null) {
//                        activity.startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
//                    }
//                    dialog.dismiss();

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(activity, "Allow Camera Permission", Toast.LENGTH_SHORT).show();
                }
            }
        });

        Gallary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent galleryIntent = null;
                    galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    activity.startActivityForResult(galleryIntent, GALLERY_REQUEST_CODE);
                    dialog.dismiss();

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(activity, "Allow Gallary Permission", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Displays the image picker dialog.
     */
    public void show() {
        if (dialog != null)
            dialog.show();
    }

    /**
     * Dismisses the image picker dialog.
     */
    public void dismiss() {
        if (dialog != null)
            dialog.dismiss();
    }


}
