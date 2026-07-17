import { Component, OnInit } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ApiService } from "../../core/api.service";
import { Mesa } from "../../core/models";
import { confirmAction, reportError, toast } from "../../shared/alerts";

@Component({
  selector: "app-admin-tables",
  standalone: true,
  imports: [FormsModule],
  templateUrl: './admin-tables.component.html',

  styleUrl: './admin-tables.component.scss',

})
export class AdminTablesComponent implements OnInit {
  mesas: Mesa[] = [];
  modalOpen = false;
  form = this.empty();
  constructor(private api: ApiService) {}
  ngOnInit(): void {
    this.load();
  }
  load(): void {
    this.api
      .mesas()
      .subscribe({ next: (data) => (this.mesas = data), error: reportError });
  }
  open(item?: Mesa): void {
    this.form = item ? { ...item } : this.empty();
    this.modalOpen = true;
  }
  close(): void {
    this.modalOpen = false;
  }
  save(): void {
    this.api.saveMesa(this.form).subscribe({
      next: () => {
        toast("Mesa guardada");
        this.close();
        this.load();
      },
      error: reportError,
    });
  }
  async delete() {
    if (
      this.form.idMesa &&
      (
        await confirmAction(
          "Eliminar mesa",
          "Si tiene atenciones se deshabilitara.",
        )
      ).isConfirmed
    )
      this.api.deleteMesa(this.form.idMesa).subscribe({
        next: () => {
          toast("Mesa actualizada");
          this.close();
          this.load();
        },
        error: reportError,
      });
  }
  private empty(): Mesa {
    return { codigo: "", numero: 1, capacidad: 2, ubicacion: "", activo: true };
  }
}
