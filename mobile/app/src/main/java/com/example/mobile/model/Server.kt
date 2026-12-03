package com.example.mobile.model

// Mismo formato JSON que ServerResponse / ServerRequest del backend
data class Server(
    val id: String = "",
    val name: String = "",
    val status: String = "",
    val mac: String = "",
    val ipv4: String = "",
    val ipv6: String = "",
    val os: String = "",
    val cpu: String = "",
    val gpu: String = "",
    val ram: String = "",
    val storage: String = "",
    val systemUser: String = "",
    val systemPassword: String = "",
    val dbUser: String = "",
    val dbPassword: String = ""
)

data class StatusRequest(val status: String)
