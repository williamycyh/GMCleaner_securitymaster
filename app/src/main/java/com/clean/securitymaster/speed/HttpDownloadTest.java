package com.clean.securitymaster.speed;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;

import fr.bmartel.speedtest.SpeedTestReport;
import fr.bmartel.speedtest.SpeedTestSocket;
import fr.bmartel.speedtest.inter.ISpeedTestListener;
import fr.bmartel.speedtest.model.SpeedTestError;

/**
 * @author erdigurbuz
 */
public class HttpDownloadTest extends Thread {

    public String fileURL = "";
    long startTime = 0;
    long endTime = 0;
    double downloadElapsedTime = 0;
    int downloadedByte = 0;
    Double finalDownloadRate = 0.0;
    boolean finished = false;
    Double instantDownloadRate = 0.0;
    int timeout = 8;

    HttpURLConnection httpsConn = null;

    public HttpDownloadTest(String fileURL) {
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

    public double getInstantDownloadRate() {
        double mbps = instantDownloadRate / 1_000_000;
        return round(mbps, 2);
    }

//    public void setInstantDownloadRate(int downloadedByte, double elapsedTime) {
//
//        if (downloadedByte >= 0) {
//            this.instantDownloadRate = round((Double) (((downloadedByte * 8) / (1000 * 1000)) / elapsedTime), 2);
//        } else {
//            this.instantDownloadRate = 0.0;
//        }
//    }

    public double getFinalDownloadRate() {
        double mbps = finalDownloadRate / 1_000_000;
        return round(mbps, 2);
    }

    public boolean isFinished() {
        return finished;
    }

    @Override
    public void run() {


        SpeedTestSocket speedTestSocket = new SpeedTestSocket();

        // add a listener to wait for speedtest completion and progress
        speedTestSocket.addSpeedTestListener(new ISpeedTestListener() {

            @Override
            public void onCompletion(SpeedTestReport report) {
                // called when download/upload is finished
//                    Log.v("speedtest", "[COMPLETED] rate in octet/s : " + report.getTransferRateOctet());
//                Log.v("speedtest", "[COMPLETED] rate in bit/s   : " + report.getTransferRateBit());

                finalDownloadRate = report.getTransferRateBit().doubleValue();
                finished = true;
            }

            @Override
            public void onError(SpeedTestError speedTestError, String errorMessage) {
                // called when a download/upload error occur
//                Log.v("speedtest", "[onError] onError : " + errorMessage);
                finished = true;
            }

            @Override
            public void onProgress(float percent, SpeedTestReport report) {
                // called to notify download/upload progress
//                Log.v("speedtest", "[PROGRESS] progress : " + percent + "%");
//                    Log.v("speedtest", "[PROGRESS] rate in octet/s : " + report.getTransferRateOctet());
//                Log.v("speedtest", "[PROGRESS] rate in bit/s   : " + report.getTransferRateBit());
                instantDownloadRate = report.getTransferRateBit().doubleValue();
            }
        });

        speedTestSocket.startFixedDownload("https://securiappweb.web.app/speedtestfile3M.testfile", 10000);


//        URL url = null;
//        downloadedByte = 0;
//        int responseCode = 0;
//
//        List<String> fileUrls = new ArrayList<>();
//        fileUrls.add(fileURL + "/speedtest1M.file");
////        fileUrls.add(fileURL + "random3000x3000.jpg");
//
//        startTime = System.currentTimeMillis();
//
//        outer:
//        for (String link : fileUrls) {
//            try {
//                url = new URL(link);
//                httpsConn = (HttpURLConnection) url.openConnection();
////                httpsConn.setSSLSocketFactory((SSLSocketFactory) SSLSocketFactory.getDefault());
////                httpsConn.setHostnameVerifier(new HostnameVerifier() {
////                    @Override
////                    public boolean verify(String hostname, SSLSession session) {
////                        return true;
////                    }
////                });
//                httpsConn.connect();
//                responseCode = httpsConn.getResponseCode();
//            } catch (Exception ex) {
//                ex.printStackTrace();
//                break outer;
//            }
//
//            try {
//                if (responseCode == HttpURLConnection.HTTP_OK) {
//                    byte[] buffer = new byte[10240];
//
//                    InputStream inputStream = httpsConn.getInputStream();
//                    int len = 0;
//
//                    while ((len = inputStream.read(buffer)) != -1) {
//                        downloadedByte += len;
//                        endTime = System.currentTimeMillis();
//                        downloadElapsedTime = (endTime - startTime) / 1000.0;
//                        setInstantDownloadRate(downloadedByte, downloadElapsedTime);
//                        if (downloadElapsedTime >= timeout) {
//                            break outer;
//                        }
//                    }
//
//                    inputStream.close();
//                    httpsConn.disconnect();
//                } else {
//                    System.out.println("Link not found...");
//                }
//            } catch (Exception ex) {
//                ex.printStackTrace();
//            }
//        }
//
//        endTime = System.currentTimeMillis();
//        downloadElapsedTime = (endTime - startTime) / 1000.0;
//        finalDownloadRate = ((downloadedByte * 8) / (1000 * 1000.0)) / downloadElapsedTime;
    }

}
