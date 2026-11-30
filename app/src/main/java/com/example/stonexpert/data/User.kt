package com.example.stonexpert.data

data class User(
    val firstName : String,
    val lastName : String,
    val email : String,
    val phone : String,
    val password : String,
    val imagePath : String = "",
    val role : String = "user",
    val isDeactivated : Boolean = false,
    val deactivatedAt : String = "",
    val deactivationCode : String = ""
){
    constructor(): this("","","","","","", "user", false, "", "")
    constructor(firstName: String, lastName: String, email: String) : this(firstName, lastName, email, "", "", "", "user", false, "", "")
}
