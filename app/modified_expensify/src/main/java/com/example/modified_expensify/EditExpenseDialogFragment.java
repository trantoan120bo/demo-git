package com.example.modified_expensify;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class EditExpenseDialogFragment extends DialogFragment {

    private Expend expense;
    private OnExpenseUpdatedListener listener;

    public interface OnExpenseUpdatedListener {
        void onExpenseUpdated(Expend updatedExpense);
    }

    public static EditExpenseDialogFragment newInstance(Expend expense) {
        EditExpenseDialogFragment fragment = new EditExpenseDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable("expense", expense);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            expense = (Expend) getArguments().getSerializable("expense");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_edit_expense, null);
        builder.setView(view);

        EditText editName = view.findViewById(R.id.edit_name);
        EditText editAmount = view.findViewById(R.id.edit_amount);
        Spinner editType = view.findViewById(R.id.edit_type);
        Spinner editCategory = view.findViewById(R.id.edit_category);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        // Hiển thị dữ liệu hiện tại
        editName.setText(expense.getName());
        editAmount.setText(String.valueOf(expense.getAmount()));

        // Thiết lập Spinner cho loại (Type)
        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.expense_types,
                android.R.layout.simple_spinner_item
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        editType.setAdapter(typeAdapter);

        // Thiết lập Spinner cho danh mục (Category)
        ArrayAdapter<CharSequence> categoryAdapter;
        if (expense.getType().equals("Chi tiêu") || expense.getType().equals("Expense") || expense.getType().equals("支出")) {
            categoryAdapter = ArrayAdapter.createFromResource(getContext(), R.array.expend_categories, android.R.layout.simple_spinner_item);
            editType.setSelection(1); // Chọn "Chi tiêu"
        } else {
            categoryAdapter = ArrayAdapter.createFromResource(getContext(), R.array.income_categories, android.R.layout.simple_spinner_item);
            editType.setSelection(0); // Chọn "Thu nhập"
        }
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        editCategory.setAdapter(categoryAdapter);
        editCategory.setSelection(categoryAdapter.getPosition(expense.getCategory()));

        editType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int arrayId = (position == 1) ? R.array.expend_categories : R.array.income_categories;
                ArrayAdapter<CharSequence> newCategoryAdapter = ArrayAdapter.createFromResource(
                        getContext(),
                        arrayId,
                        android.R.layout.simple_spinner_item
                );
                newCategoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                editCategory.setAdapter(newCategoryAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSave.setOnClickListener(v -> {
            String newName = editName.getText().toString();
            String newAmountText = editAmount.getText().toString();
            String newType = editType.getSelectedItem().toString();
            String newCategory = editCategory.getSelectedItem().toString();

            if (newName.isEmpty() || newAmountText.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            float newAmount = Float.parseFloat(newAmountText);

            // Cập nhật đối tượng Expend
            expense.setName(newName);
            expense.setAmount(newAmount);
            expense.setType(newType);
            expense.setCategory(newCategory);
            expense.setSyncStatus(DBHelper.SYNC_STATUS_UPDATED); // Đánh dấu là đã cập nhật

            // Thông báo cho Fragment biết rằng đã có bản ghi được cập nhật
            if (listener != null) {
                listener.onExpenseUpdated(expense);
            }

            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());

        return builder.create();
    }

    public void setOnExpenseUpdatedListener(OnExpenseUpdatedListener listener) {
        this.listener = listener;
    }
}