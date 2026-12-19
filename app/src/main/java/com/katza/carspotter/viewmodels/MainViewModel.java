package com.katza.carspotter.viewmodels;

import android.graphics.Bitmap;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.katza.carspotter.models.CarScan;
import com.katza.carspotter.repositories.CarRepository;
import com.katza.carspotter.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class MainViewModel extends ViewModel {
    private final CarRepository carRepository = new CarRepository();
    private final MutableLiveData<List<CarScan>> scansLiveData =
            new MutableLiveData<List<CarScan>>(new ArrayList<CarScan>());
    private final MutableLiveData<String> statusMessageLiveData = new MutableLiveData<String>();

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
                            if (scan != null && scan.getPhoto() == null && scan.getPhotoBase64() != null) {
                                scan.setPhoto(ImageUtils.base64ToBitmap(scan.getPhotoBase64()));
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
        final CarScan newScan = new CarScan("Toyota", "Corolla", "XII (E210)", "White", 0.94);
        newScan.setPhoto(squarePhoto);
        String encoded = ImageUtils.bitmapToBase64(squarePhoto, 256, 70);
        newScan.setPhotoBase64(encoded);

        List<CarScan> current = new ArrayList<CarScan>();
        if (scansLiveData.getValue() != null) {
            current.addAll(scansLiveData.getValue());
        }
        current.add(0, newScan);
        scansLiveData.setValue(current);

        carRepository.saveCarScan(newScan, new CarRepository.OnSaveCallback() {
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
}