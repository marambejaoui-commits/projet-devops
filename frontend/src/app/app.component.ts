
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Task, TaskService } from './services/task.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {

  tasks: Task[] = [];

  newTask: Task = {
    title: '',
    description: '',
    completed: false
  };

  editingId: number | null = null;
  errorMessage = '';

  constructor(private taskService: TaskService) {}

  ngOnInit(): void {
    this.loadTasks();
  }

  get completedCount(): number {
    return this.tasks.filter(task => task.completed).length;
  }

  get pendingCount(): number {
    return this.tasks.filter(task => !task.completed).length;
  }

  loadTasks(): void {
    this.taskService.getTasks().subscribe({
      next: data => {
        this.tasks = data;
        this.errorMessage = '';
      },
      error: () => {
        this.errorMessage = 'Impossible de charger les tâches. Vérifie le backend.';
      }
    });
  }

  saveTask(): void {
    if (!this.newTask.title.trim()) return;

    if (this.editingId !== null) {
      this.taskService.updateTask(this.editingId, this.newTask).subscribe({
        next: () => {
          this.resetForm();
          this.loadTasks();
        },
        error: () => this.errorMessage = 'Erreur lors de la modification.'
      });
    } else {
      this.taskService.addTask(this.newTask).subscribe({
        next: () => {
          this.resetForm();
          this.loadTasks();
        },
        error: () => this.errorMessage = 'Erreur lors de l’ajout.'
      });
    }
  }

  editTask(task: Task): void {
    this.newTask = { ...task };
    this.editingId = task.id ?? null;
  }

  deleteTask(id: number | undefined): void {
    if (id === undefined || !confirm('Supprimer cette tâche ?')) return;

    this.taskService.deleteTask(id).subscribe({
      next: () => this.loadTasks(),
      error: () => this.errorMessage = 'Erreur lors de la suppression.'
    });
  }

  toggleTask(task: Task): void {
    if (task.id === undefined) return;

    const updatedTask = { ...task, completed: !task.completed };

    this.taskService.updateTask(task.id, updatedTask).subscribe({
      next: () => this.loadTasks(),
      error: () => this.errorMessage = 'Erreur lors du changement de statut.'
    });
  }

  resetForm(): void {
    this.newTask = {
      title: '',
      description: '',
      completed: false
    };
    this.editingId = null;
    this.errorMessage = '';
  }
}
