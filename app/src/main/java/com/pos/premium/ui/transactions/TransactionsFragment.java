package com.pos.premium.ui.transactions;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.ui.adapters.TransactionAdapter;
import com.pos.premium.utils.ReceiptViewer;
import com.pos.premium.utils.SessionManager;
import java.util.*;

public class TransactionsFragment extends Fragment {
    private TransactionAdapter adapter;
    private POSRepository repository;

    public TransactionsFragment() {}

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transactions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new POSRepository(requireContext());
        SessionManager session = new SessionManager(requireContext());
        RecyclerView recycler = view.findViewById(R.id.transactionsRecycler);
        adapter = new TransactionAdapter();
        adapter.setShowProfit(session.isAdmin());
        adapter.setOnTransactionClickListener(txn -> ReceiptViewer.show(requireContext(), txn));
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        TextInputEditText searchInput = view.findViewById(R.id.searchTransactions);
        View searchBtn = view.findViewById(R.id.btnSearch);
        View clearBtn = view.findViewById(R.id.btnClearAll);

        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterTransactions(s != null ? s.toString().trim() : "");
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
        if (searchBtn != null) {
            searchBtn.setOnClickListener(v -> filterTransactions(searchInput != null && searchInput.getText() != null ? searchInput.getText().toString().trim() : ""));
        }
        if (clearBtn != null) {
            clearBtn.setOnClickListener(v -> {
                if (searchInput != null) searchInput.setText("");
                filterTransactions("");
            });
        }
        filterTransactions("");
    }

    @Override
    public void onResume() {
        super.onResume();
        filterTransactions("");
    }

    private void filterTransactions(String rawQuery) {
        String q = rawQuery.toLowerCase(Locale.US);
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Transaction> all = repository.getAllTransactionsSync();
            List<Transaction> filtered = new ArrayList<>();
            for (Transaction t : all) {
                if (q.isEmpty()
                        || (t.getTransactionId() != null && t.getTransactionId().toLowerCase(Locale.US).contains(q))
                        || (t.getItemsSummary() != null && t.getItemsSummary().toLowerCase(Locale.US).contains(q))
                        || (t.getPaymentMethod() != null && t.getPaymentMethod().toLowerCase(Locale.US).contains(q))) {
                    filtered.add(t);
                }
            }
            if (isAdded()) requireActivity().runOnUiThread(() -> adapter.submitList(filtered));
        });
    }
}