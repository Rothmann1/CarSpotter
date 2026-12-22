package com.katza.carspotter.repositories;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.katza.carspotter.models.CarScan;

import java.util.ArrayList;
import java.util.List;

public class CarRepository {
    private static final int BATCH_LIMIT = 450;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference getUserScansCollection() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return null;
        }
        return db.collection("Users").document(user.getUid()).collection("car_scans");
    }

    public void saveCarScan(final CarScan scan, final OnSaveCallback callback) {
        CollectionReference userScans = getUserScansCollection();
        if (userScans == null) {
            if (callback != null) {
                callback.onError(new IllegalStateException("User not logged in"));
            }
            return;
        }

        userScans.add(scan)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        scan.setDocumentId(documentReference.getId());
                        Log.d("firestore", "Scan saved with ID: " + documentReference.getId());
                        if (callback != null) {
                            callback.onSuccess();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w("firestore", "Error adding document", e);
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });
    }

    public void deleteCarScan(final CarScan scan, final OnDeleteCallback callback) {
        if (scan == null) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Scan is null"));
            }
            return;
        }

        CollectionReference userScans = getUserScansCollection();
        if (userScans == null) {
            if (callback != null) {
                callback.onError(new IllegalStateException("User not logged in"));
            }
            return;
        }

        if (scan.getDocumentId() != null && !scan.getDocumentId().isEmpty()) {
            userScans.document(scan.getDocumentId())
                    .delete()
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Log.d("firestore", "Scan deleted with ID: " + scan.getDocumentId());
                            if (callback != null) {
                                callback.onSuccess();
                            }
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.w("firestore", "Error deleting document", e);
                            if (callback != null) {
                                callback.onError(e);
                            }
                        }
                    });
        } else {
            userScans.whereEqualTo("timestamp", scan.getTimestamp())
                    .get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot querySnapshot) {
                            List<DocumentSnapshot> docs = querySnapshot.getDocuments();
                            if (docs.isEmpty()) {
                                if (callback != null) {
                                    callback.onSuccess();
                                }
                                return;
                            }
                            WriteBatch batch = db.batch();
                            for (DocumentSnapshot doc : docs) {
                                batch.delete(doc.getReference());
                            }
                            batch.commit()
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            if (callback != null) {
                                                callback.onSuccess();
                                            }
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            if (callback != null) {
                                                callback.onError(e);
                                            }
                                        }
                                    });
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            if (callback != null) {
                                callback.onError(e);
                            }
                        }
                    });
        }
    }

    public void getCarScans(final OnScansLoadedListener onLoaded, final OnErrorListener onError) {
        CollectionReference userScans = getUserScansCollection();
        if (userScans == null) {
            if (onLoaded != null) {
                onLoaded.onLoaded(new ArrayList<CarScan>());
            }
            return;
        }

        userScans.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<CarScan> scans = new ArrayList<CarScan>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            CarScan scan = doc.toObject(CarScan.class);
                            if (scan.getDocumentId() == null || scan.getDocumentId().isEmpty()) {
                                scan.setDocumentId(doc.getId());
                            }
                            scans.add(scan);
                        }
                        if (onLoaded != null) {
                            onLoaded.onLoaded(scans);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        if (onError != null) {
                            onError.onError(e);
                        }
                    }
                });
    }

    public void deleteAllCarScans(final OnResetCallback callback) {
        CollectionReference userScans = getUserScansCollection();
        if (userScans == null) {
            if (callback != null) {
                callback.onSuccess();
            }
            return;
        }

        userScans.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<DocumentSnapshot> docs = queryDocumentSnapshots.getDocuments();
                        if (docs.isEmpty()) {
                            if (callback != null) {
                                callback.onSuccess();
                            }
                            return;
                        }
                        deleteBatches(docs, 0, callback);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w("firestore", "Failed to fetch scans for reset", e);
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });
    }

    private void deleteBatches(final List<DocumentSnapshot> docs,
                               final int startIndex,
                               final OnResetCallback callback) {
        int endIndex = Math.min(startIndex + BATCH_LIMIT, docs.size());
        WriteBatch batch = db.batch();

        for (int i = startIndex; i < endIndex; i++) {
            batch.delete(docs.get(i).getReference());
        }

        final int nextIndex = endIndex;
        batch.commit()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        if (nextIndex < docs.size()) {
                            deleteBatches(docs, nextIndex, callback);
                        } else if (callback != null) {
                            callback.onSuccess();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w("firestore", "Failed to delete scan batch", e);
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });
    }

    public interface OnSaveCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnDeleteCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnResetCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnScansLoadedListener {
        void onLoaded(List<CarScan> scans);
    }

    public interface OnErrorListener {
        void onError(Exception e);
    }
}