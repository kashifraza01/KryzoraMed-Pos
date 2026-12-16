package com.pos.premium.ui.products;

import android.os.Bundle;
import android.view.*;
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
import java.util.List;

public class ProductsFragment extends Fragment implements ProductAdapter.OnProductClickListener {
    private ProductAdapter adapter;
    private POSRepository repository;

    public ProductsFragment() {}

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new POSRepository(requireContext());
        RecyclerView recycler = view.findViewById(R.id.productsListRecycler);
        adapter = new ProductAdapter(this);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        TextInputEditText searchInput = view.findViewById(R.id.searchProducts);
        View searchBtn = view.findViewById(R.id.btnSearchProducts);
        FloatingActionButton addFab = view.findViewById(R.id.addProductFab);

        if (searchBtn != null) {
            searchBtn.setOnClickListener(v -> {
                String q = searchInput != null && searchInput.getText() != null ? searchInput.getText().toString().trim() : "";
                POSDatabase.databaseWriteExecutor.execute(() -> {
                    List<Product> results = q.isEmpty() ? repository.getAllProducts() : repository.searchProducts(q);
                    if (isAdded()) requireActivity().runOnUiThread(() -> adapter.submitList(results));
                });
            });
        }
        if (addFab != null) {
            addFab.setOnClickListener(v -> ProductEditDialog.show(requireContext(), null, (p, isNew) -> loadProducts()));
        }
        loadProducts();
    }

    private void loadProducts() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Product> list = repository.getAllProducts();
            if (isAdded()) requireActivity().runOnUiThread(() -> adapter.submitList(list));
        });
    }

    @Override public void onProductClick(Product product) { ProductEditDialog.show(requireContext(), product, (p, isNew) -> loadProducts()); }
    @Override public void onAddToCartClick(Product product) { onProductClick(product); }
}