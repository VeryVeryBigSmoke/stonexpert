package com.example.stonexpert.utilities

import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.graphics.Rect

class HorizontalItemDecoration(private val amount: Int = 15): RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ){
        outRect.left = amount
        outRect.right = amount
    }
}