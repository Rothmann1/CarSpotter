package com.katza.carspotter.viewmodels;

import android.graphics.Bitmap;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.carspotter.BuildConfig;
import com.katza.carspotter.models.CarRarity;
import com.katza.carspotter.models.CarScan;
import com.katza.carspotter.network.CarNetClient;
import com.katza.carspotter.repositories.CarRepository;
import com.katza.carspotter.utils.ImageUtils;
import com.katza.carspotter.utils.RarityCalculator;

import java.util.ArrayList;
import java.util.List;

public class MainViewModel extends ViewModel {
    private static final long MIN_REQUEST_INTERVAL_MS = 1100L;

    private final CarRepository carRepository = new CarRepository();
    private final CarNetClient carNetClient = new CarNetClient(BuildConfig.CARNET_API_KEY);
    private final MutableLiveData<List<CarScan>> scansLiveData =
            new MutableLiveData<List<CarScan>>(new ArrayList<CarScan>());
    private final MutableLiveData<String> statusMessageLiveData = new MutableLiveData<String>();

    private boolean isRecognizing = false;
    private long lastRequestTimeMs = 0L;

    public LiveData<List<CarScan>> getScans() {
        return scansLiveData;
    }

    public LiveData<String> getStatusMessage() {
        return statusMessageLiveData;
    }

    public void loadScans() {
        carRepository.getCarScans(
                new CarRepository.OnScansLoadedListener() {
                    @Override
                    public void onLoaded(List<CarScan> scans) {
                        List<CarScan> safeList = scans != null ? scans : new ArrayList<CarScan>();
                        for (int i = 0; i < safeList.size(); i++) {
                            CarScan scan = safeList.get(i);
                            if (scan != null) {
                                CarRarity calculated = RarityCalculator.calculateRarity(scan.getMake(), scan.getModel());
                                if (calculated != CarRarity.COMMON) {
                                    scan.setRarity(calculated.name());
                                }
                                if (scan.getPhoto() == null && scan.getPhotoBase64() != null) {
                                    scan.setPhoto(ImageUtils.base64ToBitmap(scan.getPhotoBase64()));
                                }
                            }
                        }
                        scansLiveData.setValue(safeList);
                    }
                },
                new CarRepository.OnErrorListener() {
                    @Override
                    public void onError(Exception e) {
                        statusMessageLiveData.setValue("Failed to load scans");
                    }
                }
        );
    }

    public void onCarScanned(Bitmap squarePhoto) {
        if (squarePhoto == null) {
            statusMessageLiveData.setValue("No photo captured");
            return;
        }
        if (isRecognizing) {
            statusMessageLiveData.setValue("Already recognizing a car...");
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastRequestTimeMs < MIN_REQUEST_INTERVAL_MS) {
            statusMessageLiveData.setValue("Please wait a second before scanning again");
            return;
        }

        isRecognizing = true;
        lastRequestTimeMs = now;
        statusMessageLiveData.setValue("Recognizing car...");

        final String encoded = ImageUtils.bitmapToBase64(squarePhoto, 256, 70);

        carNetClient.recognizeCar(squarePhoto, new CarNetClient.RecognitionCallback() {
            @Override
            public void onSuccess(@NonNull CarScan recognizedScan) {
                isRecognizing = false;

                if (recognizedScan.getConfidence() < 0.35) {
                    int percent = (int) Math.round(recognizedScan.getConfidence() * 100);
                    statusMessageLiveData.setValue("Low confidence scan (" + percent + "%). Please try scanning again.");
                    return;
                }

                recognizedScan.setPhoto(squarePhoto);
                recognizedScan.setPhotoBase64(encoded);

                CarRarity rarity = RarityCalculator.calculateRarity(recognizedScan.getMake(), recognizedScan.getModel());
                recognizedScan.setRarity(rarity.name());

                List<CarScan> current = new ArrayList<CarScan>();
                if (scansLiveData.getValue() != null) {
                    current.addAll(scansLiveData.getValue());
                }
                current.add(0, recognizedScan);
                scansLiveData.setValue(current);

                carRepository.saveCarScan(recognizedScan, new CarRepository.OnSaveCallback() {
                    @Override
                    public void onSuccess() {
                        statusMessageLiveData.setValue("Car scan saved");
                    }

                    @Override
                    public void onError(Exception e) {
                        statusMessageLiveData.setValue("Saved locally, Firestore sync failed");
                    }
                });
            }

            @Override
            public void onError(@NonNull Exception error) {
                isRecognizing = false;
                statusMessageLiveData.setValue("Scan failed: " + error.getMessage());
            }
        });
    }

    public void deleteScan(final CarScan scan) {
        if (scan == null) return;

        List<CarScan> current = scansLiveData.getValue();
        if (current != null) {
            List<CarScan> updated = new ArrayList<CarScan>(current);
            updated.remove(scan);
            scansLiveData.setValue(updated);
        }

        carRepository.deleteCarScan(scan, new CarRepository.OnDeleteCallback() {
            @Override
            public void onSuccess() {
                statusMessageLiveData.setValue("Car scan deleted");
            }

            @Override
            public void onError(Exception e) {
                statusMessageLiveData.setValue("Failed to delete scan from Firebase");
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        carNetClient.shutdown();
    }
}