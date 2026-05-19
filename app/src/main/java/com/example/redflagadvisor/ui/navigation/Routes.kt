package com.example.redflagadvisor.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val INVITE = "invite"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val NICKNAME = "nickname"
    const val MAIN = "main"
    const val PERSON_DETAIL = "person/{personId}"
    const val PERSON_FORM = "person/form"
    const val PERSON_EDIT = "person/edit/{personId}"
    const val MEMBER_ENTRIES = "member/{userId}"

    fun personDetail(id: String) = "person/$id"
    fun personEdit(id: String) = "person/edit/$id"
    fun memberEntries(userId: String) = "member/$userId"
}
