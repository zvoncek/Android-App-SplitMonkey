package com.example.splitmonkey_1

import android.text.method.PasswordTransformationMethod
import android.widget.CheckBox
import android.widget.EditText

fun setupPasswordToggle(checkBox: CheckBox, vararg passwordFields: EditText) {
    checkBox.setOnCheckedChangeListener { _, isChecked ->
        for (field in passwordFields) {
            val cursorPosition = field.selectionStart
            field.transformationMethod = if (isChecked) {
                null       //show characters
            } else {
                PasswordTransformationMethod.getInstance()  //black circles
            }
            if (cursorPosition >= 0) {
                field.setSelection(cursorPosition.coerceAtMost(field.text.length))
            }
        }
    }
}