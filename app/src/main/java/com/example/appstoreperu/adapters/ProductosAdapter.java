package com.example.appstoreperu.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.appstoreperu.R;
import com.example.appstoreperu.entidades.Productos;

import java.util.ArrayList;

public class ProductosAdapter extends ArrayAdapter<Productos>{
    private Context context;
    private ArrayList<Productos> listaProductos;

    public ProductosAdapter(@NonNull Context context, ArrayList<Productos> listaProductos) {
        super(context, 0, listaProductos);
        this.context = context;
        this.listaProductos = listaProductos;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent){
        if (convertView == null){
            convertView = LayoutInflater.from(context).inflate(R.layout.item_productos, parent, false);
        }

        TextView tvMarcaItem = convertView.findViewById(R.id.tvMarcaItem);
        TextView tvDescripcionItem = convertView.findViewById(R.id.tvDescripcionItem);
        TextView tvPrecioItem = convertView.findViewById(R.id.tvPrecioItem);
        TextView tvStockGarantiaItem = convertView.findViewById(R.id.tvStockGarantiaItem);

        Productos producto = listaProductos.get(position);

        tvMarcaItem.setText(producto.getMarca());
        tvDescripcionItem.setText(producto.getDescripcion());
        tvPrecioItem.setText("Precio: S/ " + producto.getPrecio());
        tvStockGarantiaItem.setText("Stock: " + producto.getStock() + " | Garantía: " + producto.getGarantia() + " meses");

        return convertView;
    }
}
