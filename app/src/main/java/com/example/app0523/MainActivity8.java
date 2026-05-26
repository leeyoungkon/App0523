package com.example.app0523;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.GroundOverlayOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity8 extends AppCompatActivity implements OnMapReadyCallback {

    GoogleMap gMap;
    SupportMapFragment mapFragment;
    GroundOverlayOptions videoMark;
    private static final String TAG = "MainActivity8";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main8);
        setTitle("버스노선");

        // activity_main8.xml에 SupportMapFragment가 정의되어 있으므로 SupportMapFragment를 사용해야 합니다.
        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        String serviceUrl = "http://ws.bus.go.kr/api/rest/buspos/getBusPosByRtid";
        String serviceKey = "FkgVWik0RGNmFG0NVwsWEjInVEaEpFB%2B76BqPHIwQu3CVATAxouPee0yAA37ePRtXDKSQDlhi3h3Xsyl%2BpQsRQ%3D%3D";
        String busRouteId = "100100223";
        String strUrl = serviceUrl + "?ServiceKey=" + serviceKey + "&busRouteId=" + busRouteId;

        new DownloadWebpageTask().execute(strUrl);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        gMap = googleMap;
        gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(37.568256, 126.897240), 15));
        gMap.getUiSettings().setZoomControlsEnabled(true);
        gMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                videoMark = new GroundOverlayOptions().image(BitmapDescriptorFactory.fromResource(
                        R.drawable.presence_video_busy)).position(latLng, 100f, 100f);
                gMap.addGroundOverlay(videoMark);
            }
        });
    }

    private class DownloadWebpageTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... urls) {
            try {
                return downloadUrl(urls[0]);
            } catch (IOException e) {
                return "다운로드 실패";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && !result.equals("다운로드 실패")) {
                displayBuspos(result);
            }
        }

        private String downloadUrl(String myurl) throws IOException {
            HttpURLConnection conn = null;
            BufferedReader br = null;
            StringBuilder page = new StringBuilder();
            try {
                URL url = new URL(myurl);
                conn = (HttpURLConnection) url.openConnection();
                br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));

                String line;
                while ((line = br.readLine()) != null) {
                    page.append(line);
                }
                return page.toString();
            } catch (Exception e) {
                Log.e(TAG, "Download error", e);
            } finally {
                if (conn != null) conn.disconnect();
                if (br != null) {
                    try {
                        br.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            return page.toString();
        }

        private void displayBuspos(String result) {
            String plainNo = "";
            String gpsX = "";
            String gpsY = "";
            boolean bSet_plainNo = false;
            boolean bSet_gpsX = false;
            boolean bSet_gpsY = false;

            try {
                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                factory.setNamespaceAware(true);
                XmlPullParser xpp = factory.newPullParser();

                xpp.setInput(new StringReader(result));
                int eventType = xpp.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        String tag_name = xpp.getName();
                        if (tag_name.equals("plainNo")) bSet_plainNo = true;
                        if (tag_name.equals("gpsX")) bSet_gpsX = true;
                        if (tag_name.equals("gpsY")) bSet_gpsY = true;
                    } else if (eventType == XmlPullParser.TEXT) {
                        if (bSet_gpsX) {
                            gpsX = xpp.getText();
                            bSet_gpsX = false;
                        }
                        if (bSet_gpsY) {
                            gpsY = xpp.getText();
                            bSet_gpsY = false;
                        }
                        if (bSet_plainNo) {
                            plainNo = xpp.getText();
                            bSet_plainNo = false;
                            displayMap(gpsX, gpsY, plainNo);
                        }
                    }
                    eventType = xpp.next();
                }
            } catch (Exception e) {
                Log.e(TAG, "XML Parsing error", e);
            }
        }

        private void displayMap(String gpsX, String gpsY, String plainNo) {
            if (gMap == null) return; // 지도가 준비되지 않았으면 무시

            try {
                double latitude = Double.parseDouble(gpsY);
                double longitude = Double.parseDouble(gpsX);
                final LatLng LOC = new LatLng(latitude, longitude);

                gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(LOC, 15));
                Marker mk = gMap.addMarker(new MarkerOptions()
                        .position(LOC)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.bus))
                        .title(plainNo));
                if (mk != null) mk.showInfoWindow();
            } catch (NumberFormatException e) {
                Log.e(TAG, "Coordinate format error", e);
            }
        }
    }
}
