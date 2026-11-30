package com.example.umclimatecap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private TextView tvName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        tvName = v.findViewById(R.id.tv_profile_name);
        tvName.setText(UserProfile.getName(requireContext()));

        // tapping the name or the pencil opens the editor
        tvName.setOnClickListener(x -> showEditNameDialog());
        v.findViewById(R.id.btn_edit_name).setOnClickListener(x -> showEditNameDialog());
        return v;
    }

    private void showEditNameDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_name, null);
        TextInputEditText input = dialogView.findViewById(R.id.et_name);
        input.setText(UserProfile.getName(requireContext()));
        if (input.getText() != null) {
            input.setSelection(input.getText().length());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Edit name")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText() == null
                            ? "" : input.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(requireContext(),
                                "Name can't be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    UserProfile.setName(requireContext(), newName);
                    tvName.setText(newName);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}