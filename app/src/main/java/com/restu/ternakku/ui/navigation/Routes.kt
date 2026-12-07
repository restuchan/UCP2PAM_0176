package com.restu.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"

    const val ARG_ID = "id"

    fun detail(id: Int) = "detail/$id"

    /** id == null berarti mode tambah data. */
    fun form(id: Int? = null) = "form?id=${id ?: -1}"
}