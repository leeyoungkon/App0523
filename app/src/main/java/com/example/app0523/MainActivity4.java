package com.example.app0523;


import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity4 extends AppCompatActivity {

    private TextView txtResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main4);

        Button btnLoad = findViewById(R.id.btnLoad);
        txtResult = findViewById(R.id.txtResult);

        btnLoad.setOnClickListener(v -> loadRestaurants());
    }

    private void loadRestaurants() {

        RestaurantApi api = RetrofitClient.getRestaurantApi();

        api.findAll().enqueue(new Callback<List<RestaurantResponse>>() {

            @Override
            public void onResponse(Call<List<RestaurantResponse>> call,
                                   Response<List<RestaurantResponse>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    List<RestaurantResponse> list = response.body();

                    StringBuilder sb = new StringBuilder();

                    for (RestaurantResponse r : list) {
                        sb.append(r.getName()+":")
                                .append(r.getLatitude()+":")
                                .append(r.getLongitude()+":")
                                .append(r.getFeature())
                                .append("\n");
                    }

                    txtResult.setText(sb.toString());

                } else {
                    txtResult.setText("응답 실패");
                }
            }

            @Override
            public void onFailure(Call<List<RestaurantResponse>> call,
                                  Throwable t) {

                txtResult.setText("에러: " + t.getMessage());
            }
        });
    }
}