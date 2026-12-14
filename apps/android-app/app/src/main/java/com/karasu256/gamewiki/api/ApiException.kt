package com.karasu256.gamewiki.api

class ApiException(val status: Int, val error: String) : Exception(error)
