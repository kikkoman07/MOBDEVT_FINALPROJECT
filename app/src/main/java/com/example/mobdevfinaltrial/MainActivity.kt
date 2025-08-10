package com.example.mobdevfinaltrial

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// Data Classes
data class Region(val code: String, val name: String)
data class City(val code: String, val name: String)
data class Barangay(val code: String, val name: String)

// Retrofit API Interface
interface PsgcService {
    @GET("regions")
    suspend fun getRegions(): Response<List<Region>>

    @GET("regions/{code}/cities-municipalities")
    suspend fun getCities(@Path("code") regionCode: String): Response<List<City>>

    @GET("cities-municipalities/{code}/barangays")
    suspend fun getBarangays(@Path("code") cityCode: String): Response<List<Barangay>>
}

class MainActivity : AppCompatActivity() {

    private lateinit var regionSpinner: Spinner
    private lateinit var citySpinner: Spinner
    private lateinit var barangaySpinner: Spinner

    private lateinit var retrofit: Retrofit
    private lateinit var service: PsgcService

    private var regionList = listOf<Region>()
    private var cityList = listOf<City>()
    private var barangayList = listOf<Barangay>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Ensure this XML has the 3 spinners

        // Initialize spinners
        regionSpinner = findViewById(R.id.regionSpinner)
        citySpinner = findViewById(R.id.citySpinner)
        barangaySpinner = findViewById(R.id.barangaySpinner)

        // Initialize Retrofit
        retrofit = Retrofit.Builder()
            .baseUrl("https://psgc.gitlab.io/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        service = retrofit.create(PsgcService::class.java)

        // Load regions
        loadRegions()
    }

    private fun loadRegions() {
        lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) { service.getRegions() }
            if (response.isSuccessful && response.body() != null) {
                regionList = response.body()!!.sortedBy { it.name }
                val adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_item,
                    regionList.map { it.name }
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                regionSpinner.adapter = adapter

                regionSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val selectedRegion = regionList[position]
                        loadCities(selectedRegion.code)
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            } else {
                Toast.makeText(this@MainActivity, "Failed to load regions", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadCities(regionCode: String) {
        lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) { service.getCities(regionCode) }
            if (response.isSuccessful && response.body() != null) {
                cityList = response.body()!!.sortedBy { it.name }
                val adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_item,
                    cityList.map { it.name }
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                citySpinner.adapter = adapter

                citySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        val selectedCity = cityList[position]
                        loadBarangays(selectedCity.code)
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            } else {
                Toast.makeText(this@MainActivity, "Failed to load cities", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadBarangays(cityCode: String) {
        lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) { service.getBarangays(cityCode) }
            if (response.isSuccessful && response.body() != null) {
                barangayList = response.body()!!.sortedBy { it.name }
                val adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_item,
                    barangayList.map { it.name }
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                barangaySpinner.adapter = adapter
            } else {
                Toast.makeText(this@MainActivity, "Failed to load barangays", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
