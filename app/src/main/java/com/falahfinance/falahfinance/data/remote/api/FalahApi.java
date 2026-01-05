package com.falahfinance.falahfinance.data.remote.api;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;

public interface FalahApi {

    @GET("v1/health")
    Call<Map<String, Object>> health();

    @GET("v1/me")
    Call<Map<String, Object>> me();
}
