package com.example.taskmanager.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.taskmanager.MainActivity
import com.example.taskmanager.data.TaskDatabaseHelper
import com.example.taskmanager.model.Task

class AddTaskFragment : Fragment() {

    private lateinit var db: TaskDatabaseHelper
    private var editTask: Task? = null

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        db = TaskDatabaseHelper(context)

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        val titleInput = EditText(context).apply { hint = "Task Title" }
        val descInput = EditText(context).apply { hint = "Task Description" }
        val saveBtn = Button(context).apply { text = "Save Task" }

        layout.addView(titleInput)
        layout.addView(descInput)
        layout.addView(saveBtn)

        saveBtn.setOnClickListener {
            val title = titleInput.text.toString()
            val desc = descInput.text.toString()
            if (title.isNotEmpty()) {
                if (editTask == null) {
                    db.insertTask(Task(title = title, description = desc))
                } else {
                    editTask!!.title = title
                    editTask!!.description = desc
                    db.updateTask(editTask!!)
                }
                Toast.makeText(context, "Task Saved", Toast.LENGTH_SHORT).show()
                parentFragmentManager.beginTransaction()
                    .replace(MainActivity.CONTAINER_ID, TaskListFragment())
                    .commit()
            } else {
                Toast.makeText(context, "Title is required", Toast.LENGTH_SHORT).show()
            }
        }

        return layout
    }
}
