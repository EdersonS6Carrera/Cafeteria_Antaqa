import { Component, OnInit } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ApiService } from "../../core/api.service";
import { Rol, Usuario } from "../../core/models";
import { confirmAction, reportError, toast } from "../../shared/alerts";

@Component({
  selector: "app-admin-staff",
  standalone: true,
  imports: [FormsModule],
  templateUrl: './admin-staff.component.html',
  styleUrl: './admin-staff.component.scss',
})
export class AdminStaffComponent implements OnInit {
  roles: Rol[] = [];
  usuarios: Usuario[] = [];
  modalOpen = false;
  form = this.empty();

  constructor(private api: ApiService) {}
  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.roles().subscribe({
      next: (data) => {
        this.roles = data;
        this.form.idRol ||= data[0]?.idRol ?? 1;
      },
      error: reportError,
    });
    this.api
      .usuarios()
      .subscribe({
        next: (data) => (this.usuarios = data),
        error: reportError,
      });
  }

  open(item?: Usuario): void {
    this.form = item ? { ...item, password: "" } : this.empty();
    this.modalOpen = true;
  }
  close(): void {
    this.modalOpen = false;
  }
  save(): void {
    this.api.saveUsuario(this.form).subscribe({
      next: () => {
        toast("Personal guardado");
        this.close();
        this.load();
      },
      error: reportError,
    });
  }
  get staffInitials(): string {
    return (
      `${this.form.nombres?.[0] ?? ""}${this.form.apellidos?.[0] ?? ""}`.toUpperCase() ||
      "P"
    );
  }

  async disable(item: Usuario) {
    if (
      (
        await confirmAction(
          "Deshabilitar personal",
          "El usuario ya no podra ingresar al sistema.",
        )
      ).isConfirmed
    ) {
      this.api.saveUsuario({ ...item, activo: false, password: "" }).subscribe({
        next: () => {
          toast("Personal deshabilitado");
          this.load();
        },
        error: reportError,
      });
    }
  }

  private empty(): Usuario {
    return {
      idRol: this.roles[0]?.idRol ?? 1,
      nombres: "",
      apellidos: "",
      dni: "",
      correo: "",
      username: "",
      password: "",
      activo: true,
    };
  }
}
