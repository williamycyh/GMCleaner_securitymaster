package com.clean.securitymaster.speed;


import android.util.Log;

import java.io.DataOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;

import fr.bmartel.speedtest.SpeedTestReport;
import fr.bmartel.speedtest.SpeedTestSocket;
import fr.bmartel.speedtest.inter.ISpeedTestListener;
import fr.bmartel.speedtest.model.SpeedTestError;

/**
 * @author erdigurbuz
 */
public class HttpUploadTest extends Thread {

    public String fileURL = "";
    static double uploadedKByte = 0;
    double uploadElapsedTime = 0;
    boolean finished = false;
    double elapsedTime = 0;
    double finalUploadRate = 0.0;
    long startTime;

    public HttpUploadTest(String fileURL) {
        this.fileURL = fileURL;
    }

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd;
        try {
            bd = new BigDecimal(value);
        } catch (Exception ex) {
            return 0.0;
        }
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public boolean isFinished() {
        return finished;
    }

    public double getInstantUploadRate() {
        double mbps = uploadedKByte / 1_000_000;

        return mbps;
//        try {
//            BigDecimal bd = new BigDecimal(uploadedKByte);
//        } catch (Exception ex) {
//            return 0.0;
//        }
//
//        if (uploadedKByte >= 0) {
//            long now = System.currentTimeMillis();
//            elapsedTime = (now - startTime) / 1000.0;
//            return round((Double) (((uploadedKByte / 1000.0) * 8) / elapsedTime), 2);
//        } else {
//            return 0.0;
//        }
    }

    public double getFinalUploadRate() {
        double mbps = finalUploadRate / 1_000_000;
        return mbps;
//        return round(finalUploadRate, 2);
    }

    @Override
    public void run() {
        try {
            SpeedTestSocket speedTestSocket = new SpeedTestSocket();

            // add a listener to wait for speedtest completion and progress
            speedTestSocket.addSpeedTestListener(new ISpeedTestListener() {

                @Override
                public void onCompletion(SpeedTestReport report) {
                    // called when download/upload is finished
//                    Log.v("speedtest", "[COMPLETED] rate in octet/s : " + report.getTransferRateOctet());
//                    Log.v("speedtest", "[COMPLETED] upload rate in bit/s   : " + report.getTransferRateBit());

                    finalUploadRate = report.getTransferRateBit().doubleValue();
                    finished = true;
                }

                @Override
                public void onError(SpeedTestError speedTestError, String errorMessage) {
                    // called when a download/upload error occur
//                    Log.v("speedtest", "[onError] upload onError : " + errorMessage);
                    finished = true;
                }

                @Override
                public void onProgress(float percent, SpeedTestReport report) {
                    // called to notify download/upload progress
//                    Log.v("speedtest", "[PROGRESS] upload progress : " + percent + "%");
//                    Log.v("speedtest", "[PROGRESS] rate in octet/s : " + report.getTransferRateOctet());
//                    Log.v("speedtest", "[PROGRESS] upload rate in bit/s   : " + report.getTransferRateBit());
                    uploadedKByte = report.getTransferRateBit().doubleValue();
                }
            });

            speedTestSocket.setUploadSetupTime(6000);
            speedTestSocket.startFixedUpload("https://securiappweb.web.app",  10000000, 10000);

//            speedTestSocket.startUpload("https://securiappweb.web.app", 1000000);//1M
        } catch (Exception ex) {
            ex.printStackTrace();
        }

//        try {
//            URL url = new URL(fileURL);
//            uploadedKByte = 0;
//            startTime = System.currentTimeMillis();
//
//            ExecutorService executor = Executors.newFixedThreadPool(4);
//            for (int i = 0; i < 4; i++) {
//                executor.execute(new HandlerUpload(url));
//            }
//            executor.shutdown();
//            while (!executor.isTerminated()) {
//                try {
//                    Thread.sleep(100);
//                } catch (InterruptedException ex) {
//                }
//            }
//
//            long now = System.currentTimeMillis();
//            uploadElapsedTime = (now - startTime) / 1000.0;
//            finalUploadRate = (Double) (((uploadedKByte / 1000.0) * 8) / uploadElapsedTime);
//
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//
//        finished = true;
    }
}


//class HandlerUpload extends Thread {
//
//    URL url;
//
//    public HandlerUpload(URL url) {
//        this.url = url;
//    }
//
//    public void run() {
//        byte[] buffer = new byte[150 * 1024];
//        long startTime = System.currentTimeMillis();
//        int timeout = 8;
//
//        while (true) {
//
//            try {
//                HttpURLConnection conn = null;
//                conn = (HttpURLConnection) url.openConnection();
//                conn.setDoOutput(true);
//                conn.setRequestMethod("POST");
//                conn.setRequestProperty("Connection", "Keep-Alive");
////                conn.setSSLSocketFactory((SSLSocketFactory) SSLSocketFactory.getDefault());
////                conn.setHostnameVerifier(new HostnameVerifier() {
////                    @Override
////                    public boolean verify(String hostname, SSLSession session) {
////                        return true;
////                    }
////                });
//                conn.connect();
//                DataOutputStream dos = new DataOutputStream(conn.getOutputStream());
//
//
//                dos.write(buffer, 0, buffer.length);
//                dos.flush();
//
//                conn.getResponseCode();
//
//                HttpUploadTest.uploadedKByte += buffer.length / 1024.0;
//                long endTime = System.currentTimeMillis();
//                double uploadElapsedTime = (endTime - startTime) / 1000.0;
//                if (uploadElapsedTime >= timeout) {
//                    break;
//                }
//
//                dos.close();
//                conn.disconnect();
//            } catch (Exception ex) {
//                ex.printStackTrace();
//                break;
//            }
//        }
//    }
//}
