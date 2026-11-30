package com.example.stonexpert.utilities

import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.graphics.Rect

class VerticalItemDecoration(private val amount: Int = 30): RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ){
        outRect.top = amount
        outRect.bottom = amount
    }
}