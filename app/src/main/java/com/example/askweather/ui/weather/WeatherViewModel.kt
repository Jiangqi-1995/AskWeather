package com.example.askweather.ui.weather

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import androidx.lifecycle.switchMap
import com.example.askweather.logic.Repository
import com.example.askweather.logic.model.Location

class WeatherViewModel: ViewModel() {
    private val searchLiveData = MutableLiveData<String>()
    private val locationLiveData = MutableLiveData<Location>()
    var locationLng = ""
    var locationLat = ""
    var placeName = ""
    val weatherLiveData = locationLiveData.switchMap  { location ->
        Log.d("OVERHERE","location = $location")
        Repository.refreshWeather(location.lng,location.lat)
        //Log.d("OVERHERE","repo returns $locationLiveData")
    }
    fun refreshWeather(lng: String,lat:String){
        locationLiveData.value = Location(lng,lat)
    }
}