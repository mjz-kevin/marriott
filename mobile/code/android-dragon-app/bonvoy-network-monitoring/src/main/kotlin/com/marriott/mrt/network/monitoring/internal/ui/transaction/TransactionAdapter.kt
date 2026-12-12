package com.marriott.mrt.network.monitoring.internal.ui.transaction

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.marriott.mrt.network.monitoring.R
import com.marriott.mrt.network.monitoring.databinding.NetworkmonitoringListItemTransactionBinding
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransactionTuple
import com.marriott.mrt.network.monitoring.internal.support.TransactionDiffCallback
import java.text.DateFormat
import javax.net.ssl.HttpsURLConnection

internal class TransactionAdapter internal constructor(
        context: Context,
        private val onTransactionClick: (Long) -> Unit,
) : ListAdapter<HttpTransactionTuple, TransactionAdapter.TransactionViewHolder>(
        TransactionDiffCallback,
) {
    private val colorDefault: Int = ContextCompat.getColor(context, R.color.networkmonitoring_status_default)
    private val colorRequested: Int =
            ContextCompat.getColor(
                    context,
                    R.color.networkmonitoring_status_requested,
            )
    private val colorError: Int = ContextCompat.getColor(context, R.color.networkmonitoring_status_error)
    private val color500: Int = ContextCompat.getColor(context, R.color.networkmonitoring_status_500)
    private val color400: Int = ContextCompat.getColor(context, R.color.networkmonitoring_status_400)
    private val color300: Int = ContextCompat.getColor(context, R.color.networkmonitoring_status_300)

    override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int,
    ): TransactionViewHolder {
        val viewBinding =
                NetworkmonitoringListItemTransactionBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false,
                )
        return TransactionViewHolder(viewBinding)
    }

    override fun onBindViewHolder(
            holder: TransactionViewHolder,
            position: Int,
    ) = holder.bind(getItem(position))

    inner class TransactionViewHolder(
            private val itemBinding: NetworkmonitoringListItemTransactionBinding
    ) : RecyclerView.ViewHolder(itemBinding.root) {
        private var transactionId: Long? = null

        init {
            itemView.setOnClickListener {
                transactionId?.let {
                    onTransactionClick.invoke(it)
                }
            }
        }

        fun bind(transaction: HttpTransactionTuple) {
            transactionId = transaction.id
            itemBinding.apply {
                displayGraphQlFields(transaction.graphQlOperationName, transaction.graphQlDetected)
                path.text = buildString {
                    append(transaction.method)
                    append(" ")
                    append(transaction.getFormattedPath(encode = false))
                }
                host.text = transaction.host
                timeStart.text = DateFormat.getTimeInstance().format(transaction.requestDate)

                setProtocolImage(
                        if (transaction.isSsl) ProtocolResources.Https() else ProtocolResources.Http()
                )

                if (transaction.status === HttpTransaction.Status.Complete) {
                    code.text = transaction.responseCode.toString()
                    duration.text = transaction.durationString
                    size.text = transaction.totalSizeString
                } else {
                    code.text = ""
                    duration.text = ""
                    size.text = ""
                }
                if (transaction.status === HttpTransaction.Status.Failed) {
                    code.text = "!!!"
                }
            }

            setStatusColor(transaction)
        }

        private fun setProtocolImage(resources: ProtocolResources) {
            itemBinding.ssl.setImageDrawable(
                    AppCompatResources.getDrawable(
                            itemView.context,
                            resources.icon,
                    ),
            )
            ImageViewCompat.setImageTintList(
                    itemBinding.ssl,
                    ColorStateList.valueOf(
                            ContextCompat.getColor(itemView.context, resources.color)
                    ),
            )
        }

        private fun setStatusColor(transaction: HttpTransactionTuple) {
            val color: Int =
                    when {
                        (transaction.status === HttpTransaction.Status.Failed) -> colorError
                        (transaction.status === HttpTransaction.Status.Requested) -> colorRequested
                        (transaction.responseCode == null) -> colorDefault
                        (transaction.responseCode!! >= HttpsURLConnection.HTTP_INTERNAL_ERROR) -> color500
                        (transaction.responseCode!! >= HttpsURLConnection.HTTP_BAD_REQUEST) -> color400
                        (transaction.responseCode!! >= HttpsURLConnection.HTTP_MULT_CHOICE) -> color300
                        else -> colorDefault
                    }
            itemBinding.code.setTextColor(color)
            itemBinding.path.setTextColor(color)
        }
    }
}

private fun NetworkmonitoringListItemTransactionBinding.displayGraphQlFields(
        graphQlOperationName: String?,
        graphQLDetected: Boolean,
) {
    graphqlIcon.isVisible = graphQLDetected
    graphqlPath.isVisible = graphQLDetected

    if (graphQLDetected) {
        graphqlPath.text = graphQlOperationName ?: root.resources.getString(
                R.string.networkmonitoring_graphql_operation_is_empty
        )
    }
}
