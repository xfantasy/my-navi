package com.xi.mynavi.share

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.xi.mynavi.share.parser.ParseResult
import com.xi.mynavi.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ShareReceiverActivity : AppCompatActivity() {

    @Inject lateinit var parser: ShareIntentParser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
        if (sharedText.isNullOrBlank()) {
            finish()
            return
        }

        lifecycleScope.launch {
            when (val result = parser.parse(sharedText)) {
                is ParseResult.DirectLocation -> {
                    startActivity(Intent(this@ShareReceiverActivity, MainActivity::class.java).apply {
                        putExtra("shared_point", result.point)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                }
                is ParseResult.NeedsSearch -> {
                    startActivity(Intent(this@ShareReceiverActivity, MainActivity::class.java).apply {
                        putExtra("search_query", result.query)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                }
                is ParseResult.Failure -> {
                    Toast.makeText(this@ShareReceiverActivity, "无法解析分享内容", Toast.LENGTH_SHORT).show()
                }
            }
            finish()
        }
    }
}
