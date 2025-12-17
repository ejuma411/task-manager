package com.example.taskmanager.ui.fragments

import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.taskmanager.MainActivity
import com.example.taskmanager.data.TaskDatabaseHelper
import com.example.taskmanager.model.Task

class TaskListFragment : Fragment() {

    private lateinit var db: TaskDatabaseHelper
    private lateinit var listView: ListView
    private lateinit var noTaskView: TextView
    private var tasks = mutableListOf<Task>()

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        db = TaskDatabaseHelper(context)

        // Root layout
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        // No Task TextView (hidden initially)
        noTaskView = TextView(context).apply {
            text = "No tasks available"
            textSize = 18f
            setTypeface(null, Typeface.ITALIC)
            gravity = android.view.Gravity.CENTER
            visibility = View.GONE
        }
        layout.addView(noTaskView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)

        // ListView
        listView = ListView(context)
        val listParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
        layout.addView(listView, listParams)

        // Button layout
        val buttonLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val addButton = Button(context).apply { text = "Add Task" }

        val buttonParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        buttonLayout.addView(addButton, buttonParams)

        layout.addView(buttonLayout)

        // Navigation to AddTaskFragment
        addButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(MainActivity.CONTAINER_ID, AddTaskFragment())
                .addToBackStack(null)
                .commit()
        }


        loadTasks()
        return layout
    }

    private fun loadTasks() {
        tasks = db.getAllTasks().toMutableList()

        if (tasks.isEmpty()) {
            // No tasks: hide ListView, show "No tasks available"
            listView.visibility = View.GONE
            noTaskView.visibility = View.VISIBLE
        } else {
            // Tasks exist: show ListView, hide noTaskView
            listView.visibility = View.VISIBLE
            noTaskView.visibility = View.GONE

            val adapter = object : BaseAdapter() {
                override fun getCount(): Int = tasks.size
                override fun getItem(position: Int): Any = tasks[position]
                override fun getItemId(position: Int): Long = tasks[position].id.toLong()

                override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup?): View {
                    val context = requireContext()
                    val task = tasks[position]

                    // Horizontal layout: task info + delete button
                    val itemLayout = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        setPadding(16, 16, 16, 16)
                    }

                    // Vertical layout for title + description
                    val textLayout = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }

                    val titleView = TextView(context).apply {
                        text = task.title
                        textSize = 20f
                        setTypeface(null, Typeface.BOLD)
                    }

                    val descView = TextView(context).apply {
                        text = task.description
                        textSize = 16f
                    }

                    textLayout.addView(titleView)
                    textLayout.addView(descView)

                    // Delete button
                    val deleteBtn = Button(context).apply { text = "Delete" }
                    deleteBtn.setOnClickListener {
                        AlertDialog.Builder(context)
                            .setTitle("Delete Task")
                            .setMessage("Are you sure you want to delete this task?")
                            .setPositiveButton("Yes") { _, _ ->
                                db.deleteTask(task.id)
                                Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show()
                                loadTasks()
                            }
                            .setNegativeButton("No", null)
                            .show()
                    }

                    itemLayout.addView(textLayout)
                    itemLayout.addView(deleteBtn)

                    return itemLayout
                }
            }

            listView.adapter = adapter
        }
    }
}
