package com.example.fitmeapp.MainActivity.Helpers;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;

public class ContactHelper {

    public static class DelegationContact {
        public String name;
        public String phone;

        public DelegationContact(String name, String phone) {
            this.name = name;
            this.phone = phone;
        }
    }

    public static DelegationContact getContactFromUri(Context ctx, Uri uri) {
        String name = "";
        String number = "";

        Cursor cursor = ctx.getContentResolver().query(uri, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {

            int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
            int idIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);

            if (nameIndex >= 0)
                name = cursor.getString(nameIndex);

            String id = "";
            if (idIndex >= 0)
                id = cursor.getString(idIndex);

            Cursor phones = ctx.getContentResolver().query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                    new String[]{id},
                    null
            );

            if (phones != null && phones.moveToFirst()) {
                int phoneIndex = phones.getColumnIndex(
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                );

                if (phoneIndex >= 0)
                    number = phones.getString(phoneIndex);

                phones.close();
            }
        }

        if (cursor != null) cursor.close();

        return new DelegationContact(name, number);
    }

}
