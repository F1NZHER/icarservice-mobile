package com.example.icarservice.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Manager.SyncManager;
import com.example.icarservice.R;

public class SyncFragment extends Fragment implements SyncManager.SyncListener {

    private TextView tvSyncStatus;
    private ProgressBar progressBar;
    private Button btnSyncServices;
    private Button btnSyncPromotions;
    private Button btnSyncStations;
    private Button btnSyncAll;

    private SyncManager syncManager;
    private SessionManager sessionManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sync, container, false);

        initViews(view);
        setupManagers();
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        tvSyncStatus = view.findViewById(R.id.tvSyncStatus);
        progressBar = view.findViewById(R.id.progressBar);
        btnSyncServices = view.findViewById(R.id.btnSyncServices);
        btnSyncPromotions = view.findViewById(R.id.btnSyncPromotions);
        btnSyncStations = view.findViewById(R.id.btnSyncStations);
        btnSyncAll = view.findViewById(R.id.btnSyncAll);

        // Изначально скрываем прогресс
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        if (tvSyncStatus != null) {
            tvSyncStatus.setVisibility(View.GONE);
        }
    }

    private void setupManagers() {
        sessionManager = new SessionManager(requireContext());
        syncManager = new SyncManager(requireContext());
        syncManager.setSyncListener(this);
    }

    private void setupListeners() {
        btnSyncServices.setOnClickListener(v -> {
            // В текущей реализации SyncManager нет отдельных методов для синхронизации
            // отдельных сущностей, поэтому используем полную синхронизацию
            updateStatus("Полная синхронизация...", true);
            syncManager.syncAllData();
        });

        btnSyncPromotions.setOnClickListener(v -> {
            updateStatus("Полная синхронизация...", true);
            syncManager.syncAllData();
        });

        btnSyncStations.setOnClickListener(v -> {
            updateStatus("Полная синхронизация...", true);
            syncManager.syncAllData();
        });

        btnSyncAll.setOnClickListener(v -> {
            updateStatus("Полная синхронизация...", true);
            syncManager.syncAllData();
        });
    }

    private void updateStatus(String message, boolean showProgress) {
        if (tvSyncStatus != null) {
            tvSyncStatus.setText(message);
            tvSyncStatus.setVisibility(showProgress ? View.VISIBLE : View.GONE);
        }
        if (progressBar != null) {
            progressBar.setVisibility(showProgress ? View.VISIBLE : View.GONE);
        }
    }

    // =========================================================================
    // SyncManager.SyncListener Implementation
    // =========================================================================

    @Override
    public void onSyncStarted() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                updateStatus("Синхронизация начата...", true);
            });
        }
    }

    @Override
    public void onSyncProgress(String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                updateStatus(message, true);
            });
        }
    }

    @Override
    public void onSyncCompleted(boolean success, String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                updateStatus("", false);
                Toast.makeText(requireContext(), message,
                        success ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
            });
        }
    }
}