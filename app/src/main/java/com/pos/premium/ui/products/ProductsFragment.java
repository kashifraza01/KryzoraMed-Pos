package com.pos.premium.ui.products;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Product;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.ui.adapters.ProductAdapter;
import com.pos.premium.utils.SessionManager;
import java.util.List;

public class ProductsFragment extends Fragment implements ProductAdapter.OnProductClickListener {
    private ProductAdapter adapter;
    private POSRepository repository;
    private SessionManager sessionManager;

    public ProductsFragment() {}

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new POSRepository(requireContext());
        sessionManager = new SessionManager(requireContext());
        RecyclerView recycler = view.findViewById(R.id.productsListRecycler);
        adapter = new ProductAdapter(this);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        TextInputEditText searchInput = view.findViewById(R.id.searchProducts);
        View searchBtn = view.findViewById(R.id.btnSearchProducts);
        FloatingActionButton addFab = view.findViewById(R.id.addProductFab);

        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterProducts(s != null ? s.toString().trim() : "");
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        if (searchBtn != null) {
            searchBtn.setOnClickListener(v -> {
                String q = searchInput != null && searchInput.getText() != null ? searchInput.getText().toString().trim() : "";
                filterProducts(q);
            });
        }

        if (addFab != null) {
            if (sessionManager.isCashier()) {
                addFab.setVisibility(View.GONE);
            } else {
                addFab.setOnClickListener(v -> ProductEditDialog.show(requireContext(), null, (p, isNew) -> {
                    repository.insertProduct(p);
                    loadProducts();
                }));
            }
        }
        loadProducts();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProducts();
    }

    private void filterProducts(String q) {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Product> results = q.isEmpty() ? repository.getAllProducts() : repository.searchProducts(q);
            if (isAdded()) requireActivity().runOnUiThread(() -> adapter.submitList(results));
        });
    }

    private void loadProducts() {
        filterProducts("");
    }

    @Override
    public void onProductClick(Product product) {
        if (sessionManager.isCashier()) {
            Toast.makeText(requireContext(), product.getName() + " — Stock: " + product.getStock(), Toast.LENGTH_SHORT).show();
            return;
        }
        ProductEditDialog.show(requireContext(), product, (p, isNew) -> {
            repository.updateProduct(p);
            loadProducts();
        }, () -> {
            repository.deleteProduct(product);
            loadProducts();
        });
    }

    @Override
    public void onAddToCartClick(Product product) {
        onProductClick(product);
    }
}