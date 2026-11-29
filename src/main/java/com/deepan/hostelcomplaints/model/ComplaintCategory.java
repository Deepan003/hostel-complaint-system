package com.deepan.hostelcomplaints.model;

/** What the complaint is about. Stored in the database as text (e.g. "ELECTRICAL"). */
public enum ComplaintCategory {
    ELECTRICAL,
    PLUMBING,
    INTERNET,
    CLEANLINESS,
    FURNITURE,
    MESS,
    OTHER
}
