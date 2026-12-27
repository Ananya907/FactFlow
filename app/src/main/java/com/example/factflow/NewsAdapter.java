package com.example.factflow;

import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.Holder> {
    private final List<Article> items;
    private final int layout;

    public NewsAdapter(List<Article> items, int layout) { this.items = items; this.layout = layout; }

    static class Holder extends RecyclerView.ViewHolder {
        Holder(View v) { super(v); }
    }

    @Override public Holder onCreateViewHolder(ViewGroup p, int type) {
        return new Holder(LayoutInflater.from(p.getContext()).inflate(layout, p, false));
    }

    @Override public void onBindViewHolder(Holder h, int i) {
        Article a = items.get(i);
        View v = h.itemView;
        ((TextView) v.findViewById(R.id.title)).setText(a.title);
        ((TextView) v.findViewById(R.id.source)).setText(a.source);
        ((TextView) v.findViewById(R.id.date)).setText(a.date);
        Glide.with(v).load(a.image).placeholder(android.R.color.darker_gray)
                .error(android.R.color.darker_gray).into((ImageView) v.findViewById(R.id.image));
        v.setOnClickListener(x -> Speaker.say(x.getContext(),
                a.title + ". " + (a.description == null ? "" : a.description)));
        v.setOnLongClickListener(x -> {
            if (a.url != null && a.url.startsWith("http"))
                x.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(a.url)));
            return true;
        });
    }

    @Override public int getItemCount() { return items.size(); }

    // each card slides up and fades in as it appears
    @Override public void onViewAttachedToWindow(Holder h) {
        View v = h.itemView;
        v.setAlpha(0f);
        v.setTranslationY(80f);
        v.animate().alpha(1f).translationY(0f).setDuration(450);
    }
}
