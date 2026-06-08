package com.example.app0523;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity9 extends AppCompatActivity {

    EditText editRegion;
    Button btnSearch;
    TextView textResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main9);

        editRegion = findViewById(R.id.editRegion);
        btnSearch = findViewById(R.id.btnSearch);
        textResult = findViewById(R.id.textResult);

        btnSearch.setOnClickListener(v -> {
            String region = editRegion.getText().toString();

            if (region.isEmpty()) {
                Toast.makeText(this, "지역명을 입력하세요", Toast.LENGTH_SHORT).show();
                return;
            }

            TravelApi api = RetrofitTravelClient.getApi();

            api.getTravelPlan(region).enqueue(new Callback<TravelPlanResponse>() {
                @Override
                public void onResponse(Call<TravelPlanResponse> call, Response<TravelPlanResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        TravelPlanResponse plan = response.body();

                        StringBuilder sb = new StringBuilder();
                        sb.append("지역: ").append(plan.region).append("\n\n");

                        for (PlaceDto place : plan.famousPlaces) {
                            sb.append(place.name).append("\n");
                            sb.append(place.description).append("\n");
                            sb.append(place.reason).append("\n\n");
                        }

                        textResult.setText(sb.toString());
                    } else {
                        textResult.setText("서버 응답 오류");
                    }
                }

                @Override
                public void onFailure(Call<TravelPlanResponse> call, Throwable t) {
                    textResult.setText("통신 실패: " + t.getMessage());
                }
            });
        });
    }
}