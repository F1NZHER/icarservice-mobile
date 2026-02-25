package com.example.icarservice.Fragment;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.icarservice.Adapter.CarWithHistoryPagerAdapter;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Car;
import com.example.icarservice.R;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Database.User;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MyCarsFragment extends Fragment {

    private static final String TAG = "MyCarsFragment";

    // UI Elements
    private ViewPager2 carViewPager;
    private TabLayout tabLayout;
    private ImageButton btnPrev, btnNext;
    private TextView tvEmpty;
    private View carouselContainer;
    private ExtendedFloatingActionButton fabAddCar;
    private View adminControlsLayout;
    private Button btnManageUsers;

    // Adapter and data
    private CarWithHistoryPagerAdapter carPagerAdapter;
    private List<Car> carList;

    // Database and managers
    private AppDatabase database;
    private SessionManager sessionManager;

    // Photo handling
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int TAKE_PHOTO_REQUEST = 2;
    private static final int CAMERA_PERMISSION_REQUEST = 100;
    private static final int STORAGE_PERMISSION_REQUEST = 101;

    private String currentPhotoPath;
    private Uri currentPhotoUri;
    private boolean pendingTakePhoto = false;
    private boolean pendingPickImage = false;
    private ImageView ivPhotoPreviewDialog;
    private AlertDialog currentDialog;

    private TextView tvPageIndicator;
    private TextView tvEmptySubtitle;
    private View emptyStateContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_cars, container, false);

        // Initialize database and session manager
        database = AppDatabase.getDatabase(requireContext());
        sessionManager = new SessionManager(requireContext());

        // Check authentication
        if (!sessionManager.isLoggedIn()) {
            showLoginRequiredMessage(view);
            return view;
        }

        // Initialize views
        initViews(view);

        // Setup UI based on user role
        setupRoleBasedUI();

        // Setup carousel and listeners
        setupCarousel();
        setupListeners();

        // Adjust layout for orientation
        view.post(() -> {
            if (isAdded()) {
                setupLayoutForOrientation();
            }
        });

        // Load cars from database
        loadCars();

        return view;
    }

    /**
     * Initialize all views
     */
    private void initViews(View view) {
        carViewPager = view.findViewById(R.id.carViewPager);
        tabLayout = view.findViewById(R.id.tabLayout);
        btnPrev = view.findViewById(R.id.btnPrev);
        btnNext = view.findViewById(R.id.btnNext);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        carouselContainer = view.findViewById(R.id.carouselContainer);
        fabAddCar = view.findViewById(R.id.fabAddCar);
        adminControlsLayout = view.findViewById(R.id.adminControlsLayout);
        btnManageUsers = view.findViewById(R.id.btnManageUsers);
        tvPageIndicator = view.findViewById(R.id.tvPageIndicator);
        tvEmptySubtitle = view.findViewById(R.id.tvEmptySubtitle);
        emptyStateContainer = view.findViewById(R.id.emptyStateContainer);

        Log.d(TAG, "Views initialized");
    }

    /**
     * Setup UI based on user role (CLIENT or ADMIN)
     */
    private void setupRoleBasedUI() {
        if (sessionManager.isAdmin()) {
            Log.d(TAG, "Setting up UI for ADMIN user");
            setupAdminUI();
        } else {
            Log.d(TAG, "Setting up UI for CLIENT user");
            setupClientUI();
        }
    }

    /**
     * UI for Administrator - full access
     */
    private void setupAdminUI() {
        // Admin can add cars
        if (fabAddCar != null) {
            fabAddCar.setVisibility(View.VISIBLE);
            fabAddCar.setText("Добавить автомобиль");
            fabAddCar.setIcon(getResources().getDrawable(android.R.drawable.ic_input_add, null));
        }

        // Show admin panel
        if (adminControlsLayout != null) {
            adminControlsLayout.setVisibility(View.VISIBLE);
        }

        // Use editable carousel with edit/delete buttons
        setupEditableCarousel();
    }

    /**
     * UI for Client - view only
     */
    private void setupClientUI() {
        // Client cannot add cars
        if (fabAddCar != null) {
            fabAddCar.setVisibility(View.GONE);
        }

        // Hide admin panel
        if (adminControlsLayout != null) {
            adminControlsLayout.setVisibility(View.GONE);
        }

        // Use view-only carousel without edit/delete buttons
        setupViewOnlyCarousel();
    }

    /**
     * Show login required message
     */
    private void showLoginRequiredMessage(View view) {
        tvEmpty = view.findViewById(R.id.tvEmpty);
        if (tvEmpty != null) {
            tvEmpty.setText("Для управления автомобилями необходимо войти в систему");
            tvEmpty.setVisibility(View.VISIBLE);
        }

        carouselContainer = view.findViewById(R.id.carouselContainer);
        if (carouselContainer != null) {
            carouselContainer.setVisibility(View.GONE);
        }

        fabAddCar = view.findViewById(R.id.fabAddCar);
        if (fabAddCar != null) {
            fabAddCar.setVisibility(View.GONE);
        }

        if (adminControlsLayout != null) {
            adminControlsLayout.setVisibility(View.GONE);
        }

        Toast.makeText(requireContext(), "Пожалуйста, войдите в систему", Toast.LENGTH_LONG).show();
    }

    /**
     * Setup carousel with editable adapter (for admin)
     */
    private void setupEditableCarousel() {
        carList = new ArrayList<>();

        carPagerAdapter = new CarWithHistoryPagerAdapter(
                carList,
                new CarWithHistoryPagerAdapter.OnCarActionListener() {
                    @Override
                    public void onEditCar(Car car) {
                        showAddEditCarDialog(car);
                    }

                    @Override
                    public void onDeleteCar(Car car) {
                        showDeleteConfirmationDialog(car);
                    }
                },
                database,
                requireContext()  // Добавляем контекст
        );

        carViewPager.setAdapter(carPagerAdapter);
        setupTabLayoutMediator();
    }

    /**
     * Setup carousel with view-only adapter (for client)
     */
    private void setupViewOnlyCarousel() {
        carList = new ArrayList<>();

        carPagerAdapter = new CarWithHistoryPagerAdapter(
                carList,
                null, // No action listener
                database,
                requireContext()  // Добавляем контекст
        );

        carViewPager.setAdapter(carPagerAdapter);
        setupTabLayoutMediator();
    }

    /**
     * Setup carousel with default adapter
     */
    private void setupCarousel() {
        if (carPagerAdapter == null) {
            // Fallback to view-only if role-based setup wasn't called
            setupViewOnlyCarousel();
        }
    }

    /**
     * Setup TabLayout mediator for ViewPager2
     */
    private void setupTabLayoutMediator() {
        new TabLayoutMediator(tabLayout, carViewPager, (tab, position) -> {
            // Empty tabs for indicator only
        }).attach();

        carViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateNavigationButtons();
            }
        });
    }

    /**
     * Setup click listeners
     */
    private void setupListeners() {
        // Previous button
        btnPrev.setOnClickListener(v -> {
            int currentItem = carViewPager.getCurrentItem();
            if (currentItem > 0) {
                carViewPager.setCurrentItem(currentItem - 1, true);
            }
        });

        // Next button
        btnNext.setOnClickListener(v -> {
            int currentItem = carViewPager.getCurrentItem();
            if (currentItem < carList.size() - 1) {
                carViewPager.setCurrentItem(currentItem + 1, true);
            }
        });

        // FAB for adding car (only visible to admin)
        if (sessionManager.isAdmin() && fabAddCar != null) {
            fabAddCar.setOnClickListener(v -> {
                if (sessionManager.isLoggedIn()) {
                    showAddEditCarDialog(null);
                } else {
                    Toast.makeText(requireContext(),
                            "Для добавления автомобиля необходимо войти в систему",
                            Toast.LENGTH_LONG).show();
                }
            });
        }

        // Manage users button (admin only)
        if (sessionManager.isAdmin() && btnManageUsers != null) {
            btnManageUsers.setOnClickListener(v -> {
                Toast.makeText(requireContext(),
                        "Управление пользователями (будет реализовано в Этапе 5)",
                        Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * Update navigation buttons visibility
     */
    private void updateNavigationButtons() {
        if (!isAdded() || carViewPager == null) return;

        int currentItem = carViewPager.getCurrentItem();
        int totalItems = carList.size();

        btnPrev.setVisibility(currentItem > 0 ? View.VISIBLE : View.INVISIBLE);
        btnNext.setVisibility(currentItem < totalItems - 1 ? View.VISIBLE : View.INVISIBLE);

        if (tvPageIndicator != null && totalItems > 0) {
            tvPageIndicator.setText((currentItem + 1) + " из " + totalItems);
        }
    }

    /**
     * Setup layout based on orientation
     */
    private void setupLayoutForOrientation() {
        if (!isAdded() || getContext() == null) {
            return;
        }

        int orientation = getResources().getConfiguration().orientation;

        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            setupLandscapeLayout();
        } else {
            setupPortraitLayout();
        }

        setupTabLayout();
    }

    /**
     * Setup portrait layout
     */
    private void setupPortraitLayout() {
        if (!isAdded() || carViewPager == null) return;

        try {
            ViewGroup.LayoutParams viewPagerParams = carViewPager.getLayoutParams();
            if (viewPagerParams != null) {
                viewPagerParams.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.5);
                carViewPager.setLayoutParams(viewPagerParams);
            }

            if (tabLayout != null) {
                ViewGroup.MarginLayoutParams tabLayoutParams =
                        (ViewGroup.MarginLayoutParams) tabLayout.getLayoutParams();
                if (tabLayoutParams != null) {
                    tabLayoutParams.bottomMargin = 0;
                    tabLayout.setLayoutParams(tabLayoutParams);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting portrait layout: " + e.getMessage());
        }
    }

    /**
     * Setup landscape layout
     */
    private void setupLandscapeLayout() {
        if (!isAdded() || carViewPager == null) return;

        try {
            ViewGroup.LayoutParams viewPagerParams = carViewPager.getLayoutParams();
            if (viewPagerParams != null) {
                viewPagerParams.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.6);
                carViewPager.setLayoutParams(viewPagerParams);
            }

            if (tabLayout != null) {
                ViewGroup.MarginLayoutParams tabLayoutParams =
                        (ViewGroup.MarginLayoutParams) tabLayout.getLayoutParams();
                if (tabLayoutParams != null) {
                    tabLayoutParams.bottomMargin =
                            (int) (getResources().getDisplayMetrics().heightPixels * 0.05);
                    tabLayout.setLayoutParams(tabLayoutParams);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting landscape layout: " + e.getMessage());
        }
    }

    /**
     * Setup tab layout styling
     */
    private void setupTabLayout() {
        if (!isAdded() || tabLayout == null) return;

        try {
            for (int i = 0; i < tabLayout.getTabCount(); i++) {
                TabLayout.Tab tab = tabLayout.getTabAt(i);
                if (tab != null) {
                    View tabView = tab.view;
                    if (tabView != null) {
                        tabView.setPadding(8, 8, 8, 8);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up tab layout: " + e.getMessage());
        }
    }

    /**
     * Show add/edit car dialog
     */
    private void showAddEditCarDialog(Car existingCar) {
        // Check permissions - only admin can add/edit cars
        if (!sessionManager.isAdmin()) {
            Toast.makeText(requireContext(),
                    "Только администратор может добавлять и редактировать автомобили",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            View dialogView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.dialog_add_car_simple, null);
            builder.setView(dialogView);

            EditText etCarName = dialogView.findViewById(R.id.etCarName);
            EditText etLicensePlate = dialogView.findViewById(R.id.etLicensePlate);
            EditText etVinNumber = dialogView.findViewById(R.id.etVinNumber);
            Button btnAddPhoto = dialogView.findViewById(R.id.btnAddPhoto);
            ImageView ivPhotoPreview = dialogView.findViewById(R.id.ivPhotoPreview);
            Button btnSave = dialogView.findViewById(R.id.btnSave);
            Button btnCancel = dialogView.findViewById(R.id.btnCancel);
            TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);

            ivPhotoPreviewDialog = ivPhotoPreview;
            currentPhotoPath = null;
            currentPhotoUri = null;

            if (existingCar != null) {
                // Editing existing car
                tvDialogTitle.setText("Редактировать автомобиль");
                etCarName.setText(existingCar.carName);
                etLicensePlate.setText(existingCar.licensePlate);
                etVinNumber.setText(existingCar.vinNumber);

                if (existingCar.photoPath != null && !existingCar.photoPath.isEmpty()) {
                    currentPhotoPath = existingCar.photoPath;
                    File imgFile = new File(currentPhotoPath);
                    if (imgFile.exists()) {
                        ivPhotoPreview.setImageURI(Uri.fromFile(imgFile));
                        ivPhotoPreview.setVisibility(View.VISIBLE);
                    }
                }
            } else {
                // Adding new car
                tvDialogTitle.setText("Добавить автомобиль");
            }

            AlertDialog dialog = builder.create();
            currentDialog = dialog;

            btnAddPhoto.setOnClickListener(v -> showPhotoSelectionDialog());

            btnSave.setOnClickListener(v -> {
                String carName = etCarName.getText().toString().trim();
                String licensePlate = etLicensePlate.getText().toString().trim().toUpperCase();
                String vinNumber = etVinNumber.getText().toString().trim().toUpperCase();

                if (validateCarInput(carName, licensePlate, vinNumber)) {
                    saveCar(existingCar, carName, licensePlate, vinNumber, currentPhotoPath);
                    dialog.dismiss();
                    currentDialog = null;
                    ivPhotoPreviewDialog = null;
                }
            });

            btnCancel.setOnClickListener(v -> {
                dialog.dismiss();
                currentDialog = null;
                ivPhotoPreviewDialog = null;
            });

            dialog.show();

        } catch (Exception e) {
            Log.e(TAG, "Error showing add/edit dialog: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Ошибка создания диалога: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Show delete confirmation dialog
     */
    private void showDeleteConfirmationDialog(Car car) {
        // Check permissions - only admin can delete cars
        if (!sessionManager.isAdmin()) {
            Toast.makeText(requireContext(),
                    "Только администратор может удалять автомобили",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!isAdded() || getContext() == null) {
            return;
        }

        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Удаление автомобиля");
            builder.setMessage("Вы уверены, что хотите удалить автомобиль \"" +
                    car.carName + "\" (" + car.licensePlate + ")?\n\nЭто действие нельзя отменить.");

            builder.setPositiveButton("Удалить", (dialog, which) -> deleteCar(car));
            builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());

            AlertDialog dialog = builder.create();
            dialog.show();

            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (positiveButton != null) {
                positiveButton.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }

        } catch (Exception e) {
            Log.e(TAG, "Error showing delete dialog: " + e.getMessage());
            Toast.makeText(requireContext(), "Ошибка при удалении", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show photo selection dialog (camera or gallery)
     */
    private void showPhotoSelectionDialog() {
        String[] options = {"Сделать фото", "Выбрать из галереи", "Отмена"};

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Добавить фото автомобиля");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Take photo
                    if (checkCameraPermission()) {
                        takePhoto();
                    } else {
                        pendingTakePhoto = true;
                    }
                    break;
                case 1: // Pick from gallery
                    if (checkStoragePermission()) {
                        pickImageFromGallery();
                    } else {
                        pendingPickImage = true;
                    }
                    break;
                case 2: // Cancel
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }

    /**
     * Check camera permission
     */
    private boolean checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            if (ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(),
                    Manifest.permission.CAMERA)) {

                new AlertDialog.Builder(requireContext())
                        .setTitle("Разрешение камеры")
                        .setMessage("Для съемки фото автомобиля необходимо разрешение на использование камеры")
                        .setPositiveButton("OK", (dialog, which) -> {
                            requestPermissions(new String[]{Manifest.permission.CAMERA},
                                    CAMERA_PERMISSION_REQUEST);
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
            } else {
                requestPermissions(new String[]{Manifest.permission.CAMERA},
                        CAMERA_PERMISSION_REQUEST);
            }
            return false;
        }
        return true;
    }

    /**
     * Check storage permission
     */
    private boolean checkStoragePermission() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{Manifest.permission.READ_MEDIA_IMAGES};
        } else {
            permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permissions[0])
                != PackageManager.PERMISSION_GRANTED) {

            if (ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(),
                    permissions[0])) {

                new AlertDialog.Builder(requireContext())
                        .setTitle("Разрешение хранилища")
                        .setMessage("Для выбора фото из галереи необходимо разрешение на доступ к хранилищу")
                        .setPositiveButton("OK", (dialog, which) -> {
                            requestPermissions(permissions, STORAGE_PERMISSION_REQUEST);
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
            } else {
                requestPermissions(permissions, STORAGE_PERMISSION_REQUEST);
            }
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            switch (requestCode) {
                case CAMERA_PERMISSION_REQUEST:
                    if (pendingTakePhoto) {
                        takePhoto();
                        pendingTakePhoto = false;
                    }
                    break;

                case STORAGE_PERMISSION_REQUEST:
                    if (pendingPickImage) {
                        pickImageFromGallery();
                        pendingPickImage = false;
                    }
                    break;
            }
        } else {
            switch (requestCode) {
                case CAMERA_PERMISSION_REQUEST:
                    Toast.makeText(requireContext(),
                            "Разрешение камеры отклонено", Toast.LENGTH_LONG).show();
                    pendingTakePhoto = false;
                    break;

                case STORAGE_PERMISSION_REQUEST:
                    Toast.makeText(requireContext(),
                            "Разрешение хранилища отклонено", Toast.LENGTH_LONG).show();
                    pendingPickImage = false;
                    break;
            }

            if (!ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(), permissions[0])) {
                showPermissionSettingsDialog(requestCode);
            }
        }
    }

    /**
     * Show permission settings dialog
     */
    private void showPermissionSettingsDialog(int requestCode) {
        String permissionName;
        switch (requestCode) {
            case CAMERA_PERMISSION_REQUEST:
                permissionName = "камеры";
                break;
            case STORAGE_PERMISSION_REQUEST:
                permissionName = "хранилища";
                break;
            default:
                return;
        }

        String message = "Разрешение " + permissionName +
                " было отклонено. Для использования этой функции необходимо предоставить " +
                "разрешение в настройках приложения.";

        new AlertDialog.Builder(requireContext())
                .setTitle("Требуется разрешение")
                .setMessage(message)
                .setPositiveButton("Настройки", (dialog, which) -> openAppSettings())
                .setNegativeButton("Отмена", null)
                .show();
    }

    /**
     * Open app settings
     */
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", requireContext().getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    /**
     * Take photo with camera
     */
    private void takePhoto() {
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    currentPhotoUri = FileProvider.getUriForFile(requireContext(),
                            requireContext().getPackageName() + ".provider",
                            photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri);

                    startActivityForResult(takePictureIntent, TAKE_PHOTO_REQUEST);
                }
            } else {
                Toast.makeText(requireContext(),
                        "На устройстве нет приложения камеры", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error taking photo: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Ошибка камеры: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Pick image from gallery
     */
    private void pickImageFromGallery() {
        try {
            Intent intent;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent = new Intent(MediaStore.ACTION_PICK_IMAGES);
            } else {
                intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            }
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Выберите фото"), PICK_IMAGE_REQUEST);
        } catch (Exception e) {
            Log.e(TAG, "Error picking image: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Ошибка выбора фото: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Create image file for camera photo
     */
    private File createImageFile() {
        try {
            String timeStamp = String.valueOf(System.currentTimeMillis());
            String imageFileName = "CAR_" + timeStamp;
            File storageDir = requireContext().getExternalFilesDir("car_photos");
            if (!storageDir.exists()) {
                storageDir.mkdirs();
            }
            File image = File.createTempFile(
                    imageFileName,
                    ".jpg",
                    storageDir
            );
            currentPhotoPath = image.getAbsolutePath();
            return image;
        } catch (Exception e) {
            Log.e(TAG, "Error creating image file: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Ошибка создания файла: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == getActivity().RESULT_OK) {
            switch (requestCode) {
                case PICK_IMAGE_REQUEST:
                    if (data != null && data.getData() != null) {
                        Uri selectedImageUri = data.getData();
                        currentPhotoPath = saveImageFromUri(selectedImageUri);
                        if (currentPhotoPath != null) {
                            updatePhotoPreview();
                            Toast.makeText(requireContext(), "Фото выбрано", Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;

                case TAKE_PHOTO_REQUEST:
                    if (currentPhotoPath != null) {
                        updatePhotoPreview();
                        Toast.makeText(requireContext(), "Фото сделано", Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    }

    /**
     * Save image from URI to local file
     */
    private String saveImageFromUri(Uri imageUri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            File outputFile = createImageFile();
            if (inputStream != null && outputFile != null) {
                FileOutputStream outputStream = new FileOutputStream(outputFile);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                outputStream.close();
                inputStream.close();
                return outputFile.getAbsolutePath();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving image: " + e.getMessage(), e);
            Toast.makeText(requireContext(),
                    "Ошибка сохранения фото: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return null;
    }

    /**
     * Update photo preview in dialog
     */
    private void updatePhotoPreview() {
        if (ivPhotoPreviewDialog != null && currentPhotoPath != null) {
            try {
                File imgFile = new File(currentPhotoPath);
                if (imgFile.exists()) {
                    ivPhotoPreviewDialog.setImageURI(Uri.fromFile(imgFile));
                    ivPhotoPreviewDialog.setVisibility(View.VISIBLE);

                    ivPhotoPreviewDialog.setAlpha(0f);
                    ivPhotoPreviewDialog.animate()
                            .alpha(1f)
                            .setDuration(300)
                            .start();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error updating photo preview: " + e.getMessage(), e);
                Toast.makeText(requireContext(), "Ошибка загрузки фото", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Validate car input fields
     */
    private boolean validateCarInput(String carName, String licensePlate, String vinNumber) {
        if (carName.isEmpty()) {
            Toast.makeText(requireContext(), "Введите название автомобиля", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (carName.length() < 2) {
            Toast.makeText(requireContext(),
                    "Название автомобиля должно содержать минимум 2 символа", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (licensePlate.isEmpty()) {
            Toast.makeText(requireContext(), "Введите гос. номер", Toast.LENGTH_SHORT).show();
            return false;
        }

        // License plate format: A123BB77 or A123BB777
        if (!licensePlate.matches("[А-ЯA-Z]{1}\\d{3}[А-ЯA-Z]{2}\\d{2,3}")) {
            Toast.makeText(requireContext(),
                    "Неверный формат гос. номера. Пример: А123БВ77", Toast.LENGTH_LONG).show();
            return false;
        }

        // VIN is optional, validate only if provided
        if (!vinNumber.isEmpty()) {
            if (vinNumber.length() != 17) {
                Toast.makeText(requireContext(),
                        "VIN номер должен содержать ровно 17 символов", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (!vinNumber.matches("[A-HJ-NPR-Z0-9]{17}")) {
                Toast.makeText(requireContext(),
                        "VIN номер содержит недопустимые символы. Разрешены латинские буквы " +
                                "(кроме I, O, Q) и цифры", Toast.LENGTH_LONG).show();
                return false;
            }
        }

        return true;
    }

    /**
     * Save car to database
     */
    private void saveCar(Car existingCar, String carName, String licensePlate,
                         String vinNumber, String photoPath) {
        Log.d(TAG, "Saving car for user: " + sessionManager.getUserId());
        new SaveCarTask(existingCar, carName, licensePlate, vinNumber, photoPath).execute();
    }

    /**
     * Delete car from database
     */
    private void deleteCar(Car car) {
        new DeleteCarTask(car).execute();
    }

    /**
     * Load cars from database
     */
    private void loadCars() {
        if (!sessionManager.isLoggedIn()) {
            showLoginRequiredMessage(getView());
            return;
        }
        new LoadCarsTask().execute();
    }

    /**
     * Update UI based on car list
     */
    private void updateUI() {
        if (!isAdded()) return;

        if (carList.isEmpty()) {
            emptyStateContainer.setVisibility(View.VISIBLE);
            carouselContainer.setVisibility(View.GONE);

            tvEmpty.setText("У вас пока нет автомобилей");

            if (sessionManager.isAdmin()) {
                tvEmptySubtitle.setVisibility(View.VISIBLE);
                tvEmptySubtitle.setText("Нажмите кнопку + чтобы добавить первый автомобиль");
            } else {
                tvEmptySubtitle.setVisibility(View.VISIBLE);
                tvEmptySubtitle.setText("Обратитесь к администратору для добавления автомобиля");
            }
        } else {
            emptyStateContainer.setVisibility(View.GONE);
            carouselContainer.setVisibility(View.VISIBLE);
            carPagerAdapter.updateData(carList);
            updateNavigationButtons();
        }
    }


    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        if (getView() != null) {
            getView().post(() -> {
                if (isAdded()) {
                    setupLayoutForOrientation();
                    updateNavigationButtons();
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCars();

        if (getView() != null) {
            getView().post(() -> {
                if (isAdded()) {
                    setupLayoutForOrientation();
                }
            });
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (currentDialog != null && currentDialog.isShowing()) {
            currentDialog.dismiss();
        }
    }

    // =========================================================================
    // AsyncTask Classes
    // =========================================================================

    /**
     * AsyncTask to load cars from database
     */
    private class LoadCarsTask extends AsyncTask<Void, Void, List<Car>> {
        @Override
        protected List<Car> doInBackground(Void... voids) {
            int userId = sessionManager.getUserId();
            Log.d(TAG, "Loading cars for userId: " + userId);

            if (userId != -1) {
                try {
                    List<Car> cars = database.userDao().getCarsByUserId(userId);
                    Log.d(TAG, "Loaded cars: " + (cars != null ? cars.size() : 0));
                    return cars;
                } catch (Exception e) {
                    Log.e(TAG, "Error loading cars: " + e.getMessage(), e);
                    return new ArrayList<>();
                }
            }
            return new ArrayList<>();
        }

        @Override
        protected void onPostExecute(List<Car> cars) {
            if (!isAdded() || getActivity() == null) {
                return;
            }

            carList.clear();
            if (cars != null) {
                carList.addAll(cars);
            }
            updateUI();
        }
    }

    /**
     * AsyncTask to save car to database
     */
    private class SaveCarTask extends AsyncTask<Void, Void, Boolean> {
        private Car existingCar;
        private String carName, licensePlate, vinNumber, photoPath;
        private String errorMessage = "";

        SaveCarTask(Car existingCar, String carName, String licensePlate,
                    String vinNumber, String photoPath) {
            this.existingCar = existingCar;
            this.carName = carName;
            this.licensePlate = licensePlate;
            this.vinNumber = vinNumber;
            this.photoPath = photoPath;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                int userId = sessionManager.getUserId();
                if (userId == -1) {
                    errorMessage = "Пользователь не авторизован";
                    return false;
                }

                Log.d(TAG, "Saving car for user ID: " + userId);

                // Check if user exists
                User user = database.userDao().findByName(sessionManager.getUsername());
                if (user == null) {
                    errorMessage = "Пользователь не найден в базе данных";
                    return false;
                }

                // Check license plate uniqueness
                if (existingCar == null) {
                    int licensePlateCount = database.userDao()
                            .checkLicensePlateExists(licensePlate, userId);
                    if (licensePlateCount > 0) {
                        errorMessage = "Автомобиль с таким гос. номером уже существует";
                        return false;
                    }

                    // Check VIN uniqueness if provided
                    if (vinNumber != null && !vinNumber.isEmpty()) {
                        int vinNumberCount = database.userDao()
                                .checkVinNumberExists(vinNumber, userId);
                        if (vinNumberCount > 0) {
                            errorMessage = "Автомобиль с таким VIN номером уже существует";
                            return false;
                        }
                    }
                }

                if (existingCar != null) {
                    // Update existing car
                    existingCar.carName = carName;
                    existingCar.licensePlate = licensePlate;
                    existingCar.vinNumber = vinNumber;
                    if (photoPath != null) {
                        existingCar.photoPath = photoPath;
                    }
                    database.userDao().updateCar(existingCar);
                    Log.d(TAG, "Car updated: " + existingCar.carId);
                } else {
                    // Create new car
                    Car newCar = new Car();
                    newCar.userId = userId;
                    newCar.carName = carName;
                    newCar.licensePlate = licensePlate;
                    newCar.vinNumber = vinNumber;
                    newCar.photoPath = photoPath;
                    newCar.createdAt = System.currentTimeMillis();

                    long newCarId = database.userDao().insertCar(newCar);
                    Log.d(TAG, "New car added with ID: " + newCarId);
                }
                return true;

            } catch (Exception e) {
                errorMessage = e.getMessage();
                Log.e(TAG, "Error saving car: " + e.getMessage(), e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (!isAdded() || getActivity() == null) {
                return;
            }

            if (success) {
                Toast.makeText(requireContext(),
                        existingCar != null ? "Автомобиль обновлен" : "Автомобиль добавлен",
                        Toast.LENGTH_SHORT).show();
                loadCars();
            } else {
                String message = "Ошибка сохранения";
                if (errorMessage != null && !errorMessage.isEmpty()) {
                    message += ": " + errorMessage;
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * AsyncTask to delete car from database
     */
    private class DeleteCarTask extends AsyncTask<Void, Void, Boolean> {
        private Car car;

        DeleteCarTask(Car car) {
            this.car = car;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                database.userDao().deleteCar(car);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "Error deleting car: " + e.getMessage(), e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (!isAdded() || getActivity() == null) {
                return;
            }

            if (success) {
                Toast.makeText(requireContext(), "Автомобиль удален", Toast.LENGTH_SHORT).show();
                loadCars();
            } else {
                Toast.makeText(requireContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
            }
        }
    }
}