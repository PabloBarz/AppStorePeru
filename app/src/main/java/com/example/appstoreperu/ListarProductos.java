package com.example.appstoreperu;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.appstoreperu.adapters.ProductosAdapter;
import com.example.appstoreperu.entidades.Productos;
import com.example.appstoreperu.network.ApiConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ListarProductos extends AppCompatActivity {

    private ListView lsvProductos;
    private RequestQueue requestQueue;
    private ArrayList<Productos> listaProductos;

    private ProductosAdapter adapter;

    private void loadUI() {
        lsvProductos = findViewById(R.id.lsvProductos);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listar_productos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadUI();

        listaProductos = new ArrayList<>();
        requestQueue = Volley.newRequestQueue(this);

        adapter = new ProductosAdapter(this, listaProductos);
        lsvProductos.setAdapter(adapter);

        obtenerProductos();

        lsvProductos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Productos productoSelected = listaProductos.get(position);


                AlertDialog.Builder builder = new AlertDialog.Builder(ListarProductos.this);
                builder.setTitle(productoSelected.getDescripcion());
                builder.setMessage(
                        "ID Producto: " + productoSelected.getId() +
                                "\nMarca: " + productoSelected.getMarca() +
                                "\nPrecio: S/ " + productoSelected.getPrecio() +
                                "\nStock: " + productoSelected.getStock() +
                                "\nGarantía: " + productoSelected.getGarantia() + " meses"
                );
                builder.setPositiveButton("OK", null);

                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });
    }

    private void obtenerProductos() {
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.URL_PRODUCTOS,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray jsonArray) {
                        listaProductos.clear();

                        try {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);

                                int id = jsonObject.getInt("id");
                                int idmarca = jsonObject.getInt("idmarca");
                                String marca = jsonObject.getString("marca");
                                String descripcion = jsonObject.getString("descripcion");
                                double precio = jsonObject.getDouble("precio");
                                int stock = jsonObject.getInt("stock");
                                int garantia = jsonObject.getInt("garantia");

                                Productos producto = new Productos(
                                        id,
                                        idmarca,
                                        marca,
                                        descripcion,
                                        precio,
                                        stock,
                                        garantia
                                );

                                listaProductos.add(producto);
                            }
                            adapter.notifyDataSetChanged();

                        } catch (JSONException e) {
                            Log.e("ErrorJSON", e.toString());
                            Toast.makeText(getApplicationContext(),
                                    "Error al procesar productos",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("VolleyError", volleyError.toString());
                        Toast.makeText(getApplicationContext(),
                                "No se pudieron cargar los productos",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(jsonArrayRequest);
    }
}