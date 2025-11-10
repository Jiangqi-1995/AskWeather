package com.example.askweather.logic

import android.content.Context
import androidx.lifecycle.liveData
import com.example.askweather.AskWeatherApplication
import com.example.askweather.logic.dao.PlaceDao
import com.example.askweather.logic.model.Place
import com.example.askweather.logic.model.Weather
import com.example.askweather.logic.network.AskWeatherNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext

object Repository {
    fun savePlace(place: Place) = PlaceDao.savePlace(place)
    fun getSavedPlace() = PlaceDao.getSavedPlace()
    fun isPlaceSaved() = PlaceDao.isPlaceSaved()
    fun searchPlaces(query:String) = fire(Dispatchers.IO) {

            val placeResponse = AskWeatherNetwork.searchPlaces(query)
            if(placeResponse.status == "ok"){
                val places = placeResponse.places
                Result.success(places)
            }else{
                Result.failure(RuntimeException("response status is ${placeResponse.status}"))
            }

    }
    fun refreshWeather(lng:String,lat: String/*,placeName:String*/) = fire(Dispatchers.IO) {

            coroutineScope {
                val deferredRealtime = async {
                    AskWeatherNetwork.getRealtimeWeather(lng,lat)
                }
                val deferredDaily = async {
                    AskWeatherNetwork.getDailyWeather(lng,lat)
                }
                val realtimeResponse = deferredRealtime.await()
                val dailyResponse = deferredDaily.await()
                if(realtimeResponse.status == "ok" && dailyResponse.status == "ok"){
                    val weather = Weather(realtimeResponse.result.realtime,dailyResponse.result.daily)
                    Result.success(weather)
                }else{
                    Result.failure(RuntimeException("realtime response status is ${realtimeResponse.status}"+
                            "daily response status is ${dailyResponse.status}"))
                }
            }
    }
    private fun <T> fire(context: CoroutineContext,block:suspend()-> Result<T>) =
        liveData<Result<T>>(context) {
            val result = try{
                block()
            }catch (e: Exception){
                Result.failure<T>(e)
            }
            emit(result)
        }
}