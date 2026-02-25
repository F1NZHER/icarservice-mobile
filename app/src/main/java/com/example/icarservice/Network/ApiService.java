package com.example.icarservice.Network;

import com.example.icarservice.Models.ApiResponseWrapper;
import com.example.icarservice.Models.BaseResponse;
import com.example.icarservice.Models.LoginResponse;
import com.example.icarservice.Models.RegisterResponse;
import com.example.icarservice.Database.User;
import com.example.icarservice.Database.Service;
import com.example.icarservice.Database.Promotion;
import com.example.icarservice.Database.ServiceStation;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.Query;
import retrofit2.http.Header;
import retrofit2.http.Path;

public interface ApiService {

    // ============= АУТЕНТИФИКАЦИЯ =============

    @POST("api/v1/auth/register")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @POST("api/v1/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/v1/auth/verify-email")
    Call<BaseResponse> verifyEmail(@Body VerifyEmailRequest request);

    @POST("api/v1/auth/resend-verification")
    Call<BaseResponse> resendVerification(@Body ResendVerificationRequest request);

    @GET("api/v1/auth/me")
    Call<BaseResponse> getCurrentUser(@Header("Authorization") String token);

    @POST("api/v1/auth/logout")
    Call<BaseResponse> logout(@Header("Authorization") String token);

    // ============= СИНХРОНИЗАЦИЯ =============

    @GET("api/v1/sync/services")
    Call<ApiResponseWrapper<List<Service>>> getServices(
            @Header("Authorization") String token,
            @Query("since") long since
    );

    @GET("api/v1/sync/promotions")
    Call<ApiResponseWrapper<List<Promotion>>> getPromotions(
            @Header("Authorization") String token,
            @Query("since") long since
    );

    @GET("api/v1/sync/stations")
    Call<ApiResponseWrapper<List<ServiceStation>>> getStations(
            @Header("Authorization") String token,
            @Query("since") long since
    );


    // ============= АДМИН API =============

    @GET("api/v1/admin/users")
    Call<ApiResponseWrapper<List<User>>> getUsers(@Header("Authorization") String token);

    @POST("api/v1/admin/users")
    Call<BaseResponse> createUser(
            @Header("Authorization") String token,
            @Body User user
    );

    @PUT("api/v1/admin/users/{id}")
    Call<BaseResponse> updateUser(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body User user
    );

    @DELETE("api/v1/admin/users/{id}")
    Call<BaseResponse> deleteUser(
            @Header("Authorization") String token,
            @Path("id") int id
    );


    // Блокировка/разблокировка пользователя
    @PATCH("api/v1/admin/users/{id}/toggle-block")
    Call<BaseResponse> toggleUserBlock(@Header("Authorization") String token,
                                       @Path("id") int id);

}