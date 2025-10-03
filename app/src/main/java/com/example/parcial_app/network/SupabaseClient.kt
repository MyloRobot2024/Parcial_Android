package com.example.parcial_app.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    // REEMPLAZA ESTOS VALORES CON TUS CREDENCIALES DE SUPABASE
    private const val SUPABASE_URL = "https://mjcjmdmzklyehpbjhpnm.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im1qY2ptZG16a2x5ZWhwYmpocG5tIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTg5OTQyODMsImV4cCI6MjA3NDU3MDI4M30.PRiRULJyMolZctNjd8h98u8sTcNlGpUm_h3i1AoDDGo"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Postgrest)
        install(Storage)
    }
}