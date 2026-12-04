package com.example.assignment.database

fun convertDataToDictionary(daysOfHistoricalWeatherData: List<HistoricalWeatherData>): Map<String, List<Double>> {
    val temperature2mMeanList = mutableListOf<Double>()
    val temperature2mMaxList = mutableListOf<Double>()
    val temperature2mMinList = mutableListOf<Double>()
    val precipitationSumList = mutableListOf<Double>()
    val rainSumList = mutableListOf<Double>()
    val snowfallSumList = mutableListOf<Double>()
    val precipitationHoursList = mutableListOf<Double>()
    val windDirection10mDominantList = mutableListOf<Double>()
    val shortwaveRadiationSumList = mutableListOf<Double>()
    val windSpeed10mMeanList = mutableListOf<Double>()
    val cloudCoverMeanList = mutableListOf<Double>()

    for (dayOfData in daysOfHistoricalWeatherData) {
        temperature2mMeanList.add(dayOfData.temperature2mMean)
        temperature2mMaxList.add(dayOfData.temperature2mMax)
        temperature2mMinList.add(dayOfData.temperature2mMin)
        precipitationSumList.add(dayOfData.precipitationSum)
        rainSumList.add(dayOfData.rainSum)
        snowfallSumList.add(dayOfData.snowfallSum)
        precipitationHoursList.add(dayOfData.precipitationHours)
        windDirection10mDominantList.add(dayOfData.windDirection10mDominant.toDouble())
        shortwaveRadiationSumList.add(dayOfData.shortwaveRadiationSum)
        windSpeed10mMeanList.add(dayOfData.windSpeed10mMean)
        cloudCoverMeanList.add(dayOfData.cloudCoverMean.toDouble())
    }

    return mapOf<String, List<Double>>(
        Pair<String, List<Double>>("temperature2mMean", temperature2mMeanList),
        Pair<String, List<Double>>("temperature2mMax", temperature2mMaxList),
        Pair<String, List<Double>>("temperature2mMin", temperature2mMinList),
        Pair<String, List<Double>>("precipitationSum", precipitationSumList),
        Pair<String, List<Double>>("rainSum", rainSumList),
        Pair<String, List<Double>>("snowfallSum", snowfallSumList),
        Pair<String, List<Double>>("precipitationHours", precipitationHoursList),
        Pair<String, List<Double>>("windDirection10mDominant", windDirection10mDominantList),
        Pair<String, List<Double>>("shortwaveRadiationSum", shortwaveRadiationSumList),
        Pair<String, List<Double>>("windSpeed10mMean", windSpeed10mMeanList),
        Pair<String, List<Double>>("cloudCoverMean", cloudCoverMeanList),
    )
}


fun getTodaysDataDateList(daysOfHistoricalWeatherData: List<HistoricalWeatherData>): List<String> {
    val dateList = mutableListOf<String>()

    for (dayOfData in daysOfHistoricalWeatherData) {
        dateList.add(dayOfData.date)
    }

    return dateList
}