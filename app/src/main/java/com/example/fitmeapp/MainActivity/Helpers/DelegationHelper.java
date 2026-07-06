package com.example.fitmeapp.MainActivity.Helpers;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Helpers.ContactHelper.DelegationContact;


public class DelegationHelper {
    public static void delegateWorkout(Context context, Workout workout, DelegationContact contact) {
        if (workout == null) {
            Toast.makeText(context, "Error: No workout selected to delegate.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contact == null || contact.phone == null || contact.phone.isEmpty()) {
            Toast.makeText(context, "Error: Invalid contact selected.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show confirmation modal
        ModalHelper.showDelegationConfirmation(
                context,
                contact.name,
                contact.phone,
                workout,
                () -> sendSms(context, contact.phone, workout)
        );
    }

    private static void sendSms(Context context, String phoneNumber, Workout workout) {
        String message = DelegationMessageBuilder.buildWorkoutDelegationMessage(workout);

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + Uri.encode(phoneNumber)));
        intent.putExtra("sms_body", message);

        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "No SMS app found on this device.", Toast.LENGTH_SHORT).show();
        }
    }
}
