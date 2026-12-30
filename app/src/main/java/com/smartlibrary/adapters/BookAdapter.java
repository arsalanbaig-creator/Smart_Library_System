package com.smartlibrary.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.smartlibrary.R;
import com.smartlibrary.models.Book;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookClickListener {
        void onIssueClick(Book book);
        void onEditClick(Book book);
        void onDeleteClick(Book book);
    }

    Context context;
    List<Book> bookList;
    String mode;
    OnBookClickListener listener;

    public BookAdapter(Context context, List<Book> bookList, String mode, OnBookClickListener listener) {
        this.context = context;
        this.bookList = bookList;
        this.mode = mode;
        this.listener = listener;
    }

    public void updateList(List<Book> newList) {
        this.bookList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);
        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText("By " + book.getAuthor());
        holder.tvCategory.setText(book.getCategory());
        holder.tvQty.setText("Available: " + book.getQuantity());
        holder.tvQty.setTextColor(context.getResources().getColor(
                book.isAvailable() ? android.R.color.holo_green_dark : android.R.color.holo_red_dark));

        if ("admin".equals(mode)) {
            holder.btnIssue.setVisibility(View.GONE);
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnEdit.setOnClickListener(v -> listener.onEditClick(book));
            holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(book));
        } else {
            holder.btnIssue.setVisibility(View.VISIBLE);
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnIssue.setEnabled(book.isAvailable());
            holder.btnIssue.setOnClickListener(v -> listener.onIssueClick(book));
        }
    }

    @Override
    public int getItemCount() { return bookList.size(); }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvCategory, tvQty;
        Button btnIssue, btnEdit, btnDelete;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvBookTitle);
            tvAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvCategory = itemView.findViewById(R.id.tvBookCategory);
            tvQty = itemView.findViewById(R.id.tvBookQty);
            btnIssue = itemView.findViewById(R.id.btnIssue);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
