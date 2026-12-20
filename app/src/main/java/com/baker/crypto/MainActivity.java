package com.baker.crypto;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.JavascriptInterface;
import android.content.Context;
import android.hardware.camera2.CameraManager;
import android.content.pm.PackageManager;
import android.Manifest;
import android.widget.Toast;

public class MainActivity extends Activity {

    CameraManager cameraManager;
    String cameraId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);

        try {
            for (String id : cameraManager.getCameraIdList()) {
                if (cameraManager.getCameraCharacteristics(id)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE)) {
                    cameraId = id;
                    break;
                }
            }
        } catch (Exception e) {}

        WebView webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.addJavascriptInterface(this, "AndroidFlash");
        webView.loadUrl("file:///android_asset/index.html");

        setContentView(webView);
    }

    @JavascriptInterface
    public void turnOn() {
        runOnUiThread(() -> {
            if (checkSelfPermission(Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, 10);
                return;
            }
            switchFlash(true);
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 10 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            switchFlash(true);
        } else {
            Toast.makeText(this, "لازم تسمح باستعمال الكاميرا والفلاش", Toast.LENGTH_LONG).show();
        }
    }

    void switchFlash(boolean enabled) {
        try {
            if (cameraId == null) {
                Toast.makeText(this, "الفلاش غير متوفر", Toast.LENGTH_SHORT).show();
                return;
            }
            cameraManager.setTorchMode(cameraId, enabled);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر تشغيل الفلاش", Toast.LENGTH_SHORT).show();
        }
    }
}
