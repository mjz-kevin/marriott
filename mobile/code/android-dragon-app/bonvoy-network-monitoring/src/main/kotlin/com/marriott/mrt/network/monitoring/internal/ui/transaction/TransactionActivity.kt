package com.marriott.mrt.network.monitoring.internal.ui.transaction

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.viewpager.widget.ViewPager
import com.marriott.mrt.network.monitoring.R
import com.marriott.mrt.network.monitoring.databinding.NetworkmonitoringActivityTransactionBinding
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import com.marriott.mrt.network.monitoring.internal.support.HarUtils
import com.marriott.mrt.network.monitoring.internal.support.Sharable
import com.marriott.mrt.network.monitoring.internal.support.TransactionCurlCommandSharable
import com.marriott.mrt.network.monitoring.internal.support.TransactionDetailsHarSharable
import com.marriott.mrt.network.monitoring.internal.support.TransactionDetailsSharable
import com.marriott.mrt.network.monitoring.internal.support.shareAsFile
import com.marriott.mrt.network.monitoring.internal.support.shareAsUtf8Text
import com.marriott.mrt.network.monitoring.internal.ui.BaseNetworkMonitoringActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class TransactionActivity : BaseNetworkMonitoringActivity() {
    private val viewModel: TransactionViewModel by viewModels {
        TransactionViewModelFactory(intent.getLongExtra(EXTRA_TRANSACTION_ID, 0))
    }

    private lateinit var transactionBinding: NetworkmonitoringActivityTransactionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        transactionBinding = DataBindingUtil.setContentView(this, R.layout.networkmonitoring_activity_transaction)

        with(transactionBinding) {
            setContentView(root)
            setSupportActionBar(toolbar)
            setupViewPager(viewPager)
            tabLayout.setupWithViewPager(viewPager)
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.transactionTitle.observe(
            this,
            Observer { transactionBinding.toolbarTitle.text = it },
        )
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.networkmonitoring_transaction, menu)
        setUpUrlEncoding(menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun setUpUrlEncoding(menu: Menu) {
        val encodeUrlMenuItem = menu.findItem(R.id.encode_url)
        encodeUrlMenuItem.setOnMenuItemClickListener {
            viewModel.switchUrlEncoding()
            return@setOnMenuItemClickListener true
        }
        viewModel.encodeUrl.observe(
            this,
            Observer { encode ->
                val icon =
                    if (encode) {
                        R.drawable.networkmonitoring_ic_encoded_url_white
                    } else {
                        R.drawable.networkmonitoring_ic_decoded_url_white
                    }
                encodeUrlMenuItem.setIcon(icon)
            },
        )
    }

    override fun onOptionsItemSelected(item: MenuItem) =
        when (item.itemId) {
            R.id.share_text ->
                shareTransactionAsText { transaction ->
                    val encodeUrls = viewModel.encodeUrl.value!!
                    TransactionDetailsSharable(transaction, encodeUrls)
                }
            R.id.share_curl ->
                shareTransactionAsText { transaction ->
                    TransactionCurlCommandSharable(transaction)
                }
            R.id.share_file ->
                shareTransactionAsFile(EXPORT_TXT_FILE_NAME) { transaction ->
                    val encodeUrls = viewModel.encodeUrl.value!!
                    TransactionDetailsSharable(transaction, encodeUrls)
                }
            R.id.share_har ->
                shareTransactionAsFile(EXPORT_HAR_FILE_NAME) { transaction ->
                    TransactionDetailsHarSharable(
                        HarUtils.harStringFromTransactions(
                            listOf(transaction),
                            getString(R.string.networkmonitoring_name),
                            getString(R.string.networkmonitoring_version),
                        ),
                    )
                }
            else -> super.onOptionsItemSelected(item)
        }

    private fun shareTransactionAsText(block: (HttpTransaction) -> Sharable): Boolean {
        val transaction = viewModel.transaction.value
        if (transaction == null) {
            showToast(getString(R.string.networkmonitoring_request_not_ready))
            return true
        }
        val sharable = block(transaction)
        lifecycleScope.launch {
            val shareIntent =
                sharable.shareAsUtf8Text(
                    activity = this@TransactionActivity,
                    intentTitle = getString(R.string.networkmonitoring_share_transaction_title),
                    intentSubject = getString(R.string.networkmonitoring_share_transaction_subject),
                )
            startActivity(shareIntent)
        }
        return true
    }

    private fun shareTransactionAsFile(
            fileName: String,
            block: suspend (HttpTransaction) -> Sharable,
    ): Boolean {
        lifecycleScope.launch {
            val transaction = viewModel.transaction.value
            if (transaction == null) {
                showToast(getString(R.string.networkmonitoring_request_not_ready))
                return@launch
            }

            val sharable = block(transaction)
            val shareIntent =
                withContext(Dispatchers.IO) {
                    sharable.shareAsFile(
                        activity = this@TransactionActivity,
                        fileName = fileName,
                        intentTitle = getString(R.string.networkmonitoring_share_transaction_title),
                        intentSubject = getString(R.string.networkmonitoring_share_transaction_subject),
                        clipDataLabel = "transaction",
                    )
                }
            if (shareIntent != null) {
                startActivity(shareIntent)
            } else {
                Toast.makeText(applicationContext, R.string.networkmonitoring_export_no_file, Toast.LENGTH_SHORT).show()
            }
        }
        return true
    }

    private fun setupViewPager(viewPager: ViewPager) {
        viewPager.adapter = TransactionPagerAdapter(this, supportFragmentManager)
        viewPager.addOnPageChangeListener(
            object : ViewPager.SimpleOnPageChangeListener() {
                override fun onPageSelected(position: Int) {
                    selectedTabPosition = position
                }
            },
        )
        viewPager.currentItem = selectedTabPosition
    }

    companion object {
        private const val EXPORT_TXT_FILE_NAME = "transaction.txt"
        private const val EXPORT_HAR_FILE_NAME = "transaction.har"
        private const val EXTRA_TRANSACTION_ID = "transaction_id"
        private var selectedTabPosition = 0

        fun start(
            context: Context,
            transactionId: Long,
        ) {
            val intent = Intent(context, TransactionActivity::class.java)
            intent.putExtra(EXTRA_TRANSACTION_ID, transactionId)
            context.startActivity(intent)
        }
    }
}
