package com.example.gestational_diabetes;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface APIService {
    @FormUrlEncoded
    @POST("doctor_register.php")
    Call<String> registerDoctor(
            @Field("fullname") String fullname,
            @Field("gender") String gender,
            @Field("phone_number") String phoneNumber,
            @Field("email") String email,
            @Field("specialization") String specialization,
            @Field("experience") String experience,
            @Field("username") String username,
            @Field("password") String password,
            @Field("confirm_password") String confirmPassword
    );
}
