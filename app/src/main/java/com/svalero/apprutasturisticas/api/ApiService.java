package com.svalero.apprutasturisticas.api;

import com.svalero.apprutasturisticas.dto.CategoriaDto;
import com.svalero.apprutasturisticas.dto.PuntoInteresDto;
import com.svalero.apprutasturisticas.dto.ResenaDto;
import com.svalero.apprutasturisticas.dto.RutaDto;
import com.svalero.apprutasturisticas.dto.UsuarioDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ---------------- CATEGORIAS ----------------
    @GET("categorias")
    Call<List<CategoriaDto>> getCategorias(
            @Query("activa") Boolean activa,
            @Query("nombre") String nombre,
            @Query("ordenPrioridad") Integer ordenPrioridad
    );

    @GET("categorias/{id}")
    Call<CategoriaDto> getCategoria(@Path("id") long id);

    @POST("categorias")
    Call<CategoriaDto> addCategoria(@Body CategoriaDto dto);

    @PUT("categorias/{id}")
    Call<CategoriaDto> updateCategoria(@Path("id") long id, @Body CategoriaDto dto);

    @DELETE("categorias/{id}")
    Call<Void> deleteCategoria(@Path("id") long id);


    // ---------------- PUNTOS ----------------
    @GET("puntos")
    Call<List<PuntoInteresDto>> getPuntos(
            @Query("categoriaId") Long categoriaId,
            @Query("abiertoActualmente") Boolean abiertoActualmente,
            @Query("abierto") Boolean abierto,
            @Query("nombre") String nombre,
            @Query("puntuacionMedia") Float puntuacionMedia
    );

    @GET("puntos/{id}")
    Call<PuntoInteresDto> getPunto(@Path("id") long id);

    @POST("puntos")
    Call<PuntoInteresDto> addPunto(@Body PuntoInteresDto dto);

    @PUT("puntos/{id}")
    Call<PuntoInteresDto> updatePunto(@Path("id") long id, @Body PuntoInteresDto dto);

    @DELETE("puntos/{id}")
    Call<Void> deletePunto(@Path("id") long id);


    // ---------------- RESEÑAS ----------------
    @GET("resenas")
    Call<List<ResenaDto>> getResenas(
            @Query("editada") Boolean editada,
            @Query("likes") Integer likes,
            @Query("valoracion") Integer valoracion
    );

    @GET("resenas/{id}")
    Call<ResenaDto> getResena(@Path("id") long id);

    @POST("resenas")
    Call<ResenaDto> addResena(@Body ResenaDto dto);

    @PUT("resenas/{id}")
    Call<ResenaDto> updateResena(@Path("id") long id, @Body ResenaDto dto);

    @DELETE("resenas/{id}")
    Call<Void> deleteResena(@Path("id") long id);


    // ---------------- RUTAS ----------------
    @GET("rutas")
    Call<List<RutaDto>> getRutas(
            @Query("dificultad") String dificultad,
            @Query("publica") Boolean publica,
            @Query("titulo") String titulo
    );

    @GET("rutas/{id}")
    Call<RutaDto> getRuta(@Path("id") long id);

    @POST("rutas")
    Call<RutaDto> addRuta(@Body RutaDto dto);

    @PUT("rutas/{id}")
    Call<RutaDto> updateRuta(@Path("id") long id, @Body RutaDto dto);

    @DELETE("rutas/{id}")
    Call<Void> deleteRuta(@Path("id") long id);


    // ---------------- USUARIOS ----------------
    @GET("usuarios")
    Call<List<UsuarioDto>> getUsuarios(
            @Query("premium") Boolean premium,
            @Query("nivelExperiencia") Integer nivelExperiencia,
            @Query("username") String username
    );

    @GET("usuarios/{id}")
    Call<UsuarioDto> getUsuario(@Path("id") long id);

    @POST("usuarios")
    Call<UsuarioDto> addUsuario(@Body UsuarioDto dto);

    @PUT("usuarios/{id}")
    Call<UsuarioDto> updateUsuario(@Path("id") long id, @Body UsuarioDto dto);

    @DELETE("usuarios/{id}")
    Call<Void> deleteUsuario(@Path("id") long id);

}