package hu.assignment.shopping.data

import androidx.annotation.StringRes
import hu.assignment.shopping.R

enum class Category(@StringRes val label: Int) {
    FOOD(R.string.cat_food),
    DRINK(R.string.cat_drink),
    HOUSEHOLD(R.string.cat_household),
    TOILETRIES(R.string.cat_toiletries),
    OTHER(R.string.cat_other)
}
