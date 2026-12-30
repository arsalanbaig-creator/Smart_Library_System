package com.smartlibrary.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.smartlibrary.R;
import com.smartlibrary.models.IssuedBook;
import java.util.List;

public class IssuedBookAdapter extends RecyclerView.Adapter<IssuedBookAdapter.ViewHolder> {

    public interface OnReturnClickListener {
        void onReturnClick(IssuedBook issuedBook);
    }

    Context context;
    List<IssuedBook> list;
    boolean showReturn;
    OnReturnClickListener listener;

    public IssuedBookAdapter(Context context, List<IssuedBook> list, boolean showReturn, OnReturnClickListener listener) {
        this.context = context;
        this.list = list;
        this.showReturn = showReturn;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_issued_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IssuedBook item = list.get(position);
        holder.tvTitle.setText(item.getBookTitle());
        holder.tvStudent.setText("Student: " + item.getStudentName());
        holder.tvIssueDate.setText("Issued: " + item.getIssueDate());
        holder.tvReturnDate.setText("Due: " + item.getReturnDate());

        if (showReturn) {
            holder.btnReturn.setVisibility(View.VISIBLE);
            holder.btnReturn.setOnClickListener(v -> listener.onReturnClick(item));
        } else {
            holder.btnReturn.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvStudent, tvIssueDate, tvReturnDate;
        Button btnReturn;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvIssuedTitle);
            tvStudent = itemView.findViewById(R.id.tvStudentName);
            tvIssueDate = itemView.findViewById(R.id.tvIssueDate);
            tvReturnDate = itemView.findViewById(R.id.tvReturnDate);
            btnReturn = itemView.findViewById(R.id.btnReturn);
        }
    }
}
