package com.example.grocerryapp

import android.app.Dialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(),GrocerryRVAdapter.GrocerryItemClickInterface {

    lateinit var itemRV: RecyclerView
    lateinit var addFAB: FloatingActionButton
    lateinit var list: List<GrocerryItems>
    lateinit var grocerryRVAdapter: GrocerryRVAdapter
    lateinit var grocerryViewModal: GrocerryViewModal
    lateinit var totalTV: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        itemRV = findViewById(R.id.idRVItems)
        addFAB = findViewById(R.id.idFABAdd)
        totalTV = findViewById(R.id.idTVTotalAmount)
        list = ArrayList<GrocerryItems>()
        grocerryRVAdapter = GrocerryRVAdapter(list,this)
        itemRV.layoutManager = LinearLayoutManager(this)
        itemRV.adapter = grocerryRVAdapter
        val grocerryRepository = GrocerryRepository(GrocerryDatabase(this))
        val factory = GrocerryViewModalFactory(grocerryRepository)
        grocerryViewModal = ViewModelProvider(this, factory)[GrocerryViewModal::class.java]
        grocerryViewModal.allGroceryItems().observe(this, Observer {
            grocerryRVAdapter.list = it
            grocerryRVAdapter.notifyDataSetChanged()
            var total = 0
            for (item in it) {
                total += (item.itemPrice * item.itemQuantity)
            }
            totalTV.text = "Total: Rs. $total"
        })

        addFAB.setOnClickListener{
            openDialog()

        }





    }

    fun openDialog(itemToEdit: GrocerryItems? = null){
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.grocerry_add_dialog)
        val cancelBtn = dialog.findViewById<Button>(R.id.idBtnCancel)
        val addBtn = dialog.findViewById<Button>(R.id.idBtnAdd)
        val itemEdt = dialog.findViewById<EditText>(R.id.idEdtItemName)
        val itemPriceEdt = dialog.findViewById<EditText>(R.id.idEdtItemPrice)
        val itemQuantityEdt = dialog.findViewById<EditText>(R.id.idEdtItemQuantity)
        
        if (itemToEdit != null) {
            itemEdt.setText(itemToEdit.itemName)
            itemPriceEdt.setText(itemToEdit.itemPrice.toString())
            itemQuantityEdt.setText(itemToEdit.itemQuantity.toString())
            addBtn.text = "Update"
        }

        cancelBtn.setOnClickListener{
            dialog.dismiss()
        }
        addBtn.setOnClickListener{
            val itemName : String = itemEdt.text.toString()
            val itemPrice : String = itemPriceEdt.text.toString()
            val itemQuantity : String = itemQuantityEdt.text.toString()
            if(itemName.isNotEmpty() && itemPrice.isNotEmpty() && itemQuantity.isNotEmpty()){
                val qty : Int = itemQuantity.toInt()
                val pr : Int = itemPrice.toInt()
                if (itemToEdit == null) {
                    val items = GrocerryItems(itemName,qty,pr)
                    grocerryViewModal.insert(items)
                    Toast.makeText(applicationContext, "Item added successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    itemToEdit.itemName = itemName
                    itemToEdit.itemPrice = pr
                    itemToEdit.itemQuantity = qty
                    grocerryViewModal.update(itemToEdit)
                    Toast.makeText(applicationContext, "Item updated successfully!", Toast.LENGTH_SHORT).show()
                }
                grocerryRVAdapter.notifyDataSetChanged()
                dialog.dismiss()
            }else{
                Toast.makeText(applicationContext, "Please enter all data!", Toast.LENGTH_SHORT).show()
            }

        }
        dialog.show()

    }

    override fun onItemClickForEdit(grocerryItems: GrocerryItems) {
        openDialog(grocerryItems)
    }

    override fun onItemClick(grocerryItems: GrocerryItems) {
        grocerryViewModal.delete(grocerryItems)
        grocerryRVAdapter.notifyDataSetChanged()
        Toast.makeText(applicationContext, "Item Deleted Successfully!", Toast.LENGTH_SHORT).show()
    }
}
