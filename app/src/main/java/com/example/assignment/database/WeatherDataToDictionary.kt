package com.example.assignment.database

fun convertDataToDictionary(daysOfHistoricalWeatherData: List<HistoricalWeatherData>): Map<String, List<Any>> {
    val dateList = mutableListOf<String>()
    val temperature2mMeanList = mutableListOf<Double>()
    val temperature2mMaxList = mutableListOf<Double>()
    val temperature2mMinList = mutableListOf<Double>()
    val precipitationSumList = mutableListOf<Double>()
    val rainSumList = mutableListOf<Double>()
    val snowfallSumList = mutableListOf<Double>()
    val precipitationHoursList = mutableListOf<Double>()
    val windDirection10mDominantList = mutableListOf<Int>()
    val shortwaveRadiationSumList = mutableListOf<Double>()
    val windSpeed10mMeanList = mutableListOf<Double>()
    val cloudCoverMeanList = mutableListOf<Int>()

    for (dayOfData in daysOfHistoricalWeatherData) {
        dateList.add(dayOfData.date)
        temperature2mMeanList.add(dayOfData.temperature2mMean)
        temperature2mMaxList.add(dayOfData.temperature2mMax)
        temperature2mMinList.add(dayOfData.temperature2mMin)
        precipitationSumList.add(dayOfData.precipitationSum)
        rainSumList.add(dayOfData.rainSum)
        snowfallSumList.add(dayOfData.snowfallSum)
        precipitationHoursList.add(dayOfData.precipitationHours)
        windDirection10mDominantList.add(dayOfData.windDirection10mDominant)
        shortwaveRadiationSumList.add(dayOfData.shortwaveRadiationSum)
        windSpeed10mMeanList.add(dayOfData.windSpeed10mMean)
        cloudCoverMeanList.add(dayOfData.cloudCoverMean)
    }

    return mapOf<String, List<Any>>(
        Pair<String, List<Any>>("dateList", dateList),
        Pair<String, List<Any>>("temperature2mMeanList", temperature2mMeanList),
        Pair<String, List<Any>>("temperature2mMaxList", temperature2mMaxList),
        Pair<String, List<Any>>("temperature2mMinList", temperature2mMinList),
        Pair<String, List<Any>>("precipitationSumList", precipitationSumList),
        Pair<String, List<Any>>("rainSumList", rainSumList),
        Pair<String, List<Any>>("snowfallSumList", snowfallSumList),
        Pair<String, List<Any>>("precipitationHoursList", precipitationHoursList),
        Pair<String, List<Any>>("windDirection10mDominantList", windDirection10mDominantList),
        Pair<String, List<Any>>("shortwaveRadiationSumList", shortwaveRadiationSumList),
        Pair<String, List<Any>>("windSpeed10mMeanList", windSpeed10mMeanList),
        Pair<String, List<Any>>("cloudCoverMeanList", cloudCoverMeanList),
    )
}