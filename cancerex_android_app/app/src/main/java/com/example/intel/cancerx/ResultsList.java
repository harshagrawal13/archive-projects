package com.example.intel.cancerx;

import android.app.Activity;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class ResultsList extends ArrayAdapter<Results> {
    private Activity context;
    private List<Results> resultsList;

    public ResultsList(Activity context, List<Results> resultsList){
        super(context, R.layout.list_layout, resultsList);
        this.context=context;
        this.resultsList=resultsList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View listViewItem = inflater.inflate(R.layout.list_layout, null, true);
        TextView textViewDate = listViewItem.findViewById(R.id.textViewDate);
        TextView textViewResults = listViewItem.findViewById(R.id.textViewResults);

        Results results = resultsList.get(position);
        textViewDate.setText(results.getDate());
        textViewResults.setText(results.getResults());

        return listViewItem;
    }


}
