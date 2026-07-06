package com.example.fitmeapp.MainActivity.Helpers;

import android.content.Context;
import android.telephony.SmsManager;
import android.widget.Toast;

public class SmsHelper {

    public static void sendSms(Context ctx, String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(ctx, "SMS sent successfully!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(ctx, "Failed to send SMS", Toast.LENGTH_SHORT).show();
        }
    }
}
