# Bai tap 3: Logic Don thuoc va Cascade

## 1. Phan tich loi

`Prescription` la entity cha, `PrescriptionDetail` la entity con. Khi tao mot don thuoc moi, cac dong chi tiet thuoc moi chi la object tam thoi trong bo nho, chua duoc Hibernate quan ly.

Neu `@OneToMany` khong khai bao cascade, lenh `session.save(prescription)` chi luu `Prescription`. Hibernate khong tu dong luu cac `PrescriptionDetail` dang nam trong danh sach `details`. Den luc flush, Hibernate thay entity cha dang tham chieu den cac entity con chua duoc luu nen phat sinh loi:

```text
TransientObjectException: object references an unsaved transient instance
```

Dung `cascade = CascadeType.ALL` giup thao tac tren don thuoc duoc lan truyen xuong chi tiet:

- `PERSIST`: luu don thuoc thi tu dong luu chi tiet.
- `MERGE`: cap nhat don thuoc thi co the cap nhat chi tiet.
- `REMOVE`: xoa don thuoc thi xoa chi tiet.
- `REFRESH`, `DETACH`: dong bo trang thai quan ly entity.

`orphanRemoval = true` duoc dung de khi mot chi tiet bi go khoi danh sach `details`, dong do cung bi xoa khoi database.

## 2. Vi sao dung FetchType.LAZY?

Mot don thuoc co the co nhieu dong chi tiet. Neu dung eager loading, moi lan lay `Prescription`, Hibernate se lay luon toan bo danh sach chi tiet du co can hay khong. Dieu nay lam tang so luong du lieu nap vao bo nho, co the tao SQL phuc tap va lam cham cac man hinh chi can thong tin tong quan cua don thuoc.

`FetchType.LAZY` giup chi lay danh sach `details` khi code that su truy cap `prescription.getDetails()`. Voi `@OneToMany`, LAZY cung la mac dinh, nhung khai bao ro rang giup mapping de doc va dung voi yeu cau bai tap.

## 3. Mapping da trien khai

```java
@OneToMany(
        mappedBy = "prescription",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
)
private List<PrescriptionDetail> details = new ArrayList<>();
```

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "prescription_id", nullable = false)
private Prescription prescription;
```

Helper method trong `Prescription`:

```java
public void addDetail(PrescriptionDetail detail) {
    details.add(detail);
    detail.setPrescription(this);
}
```

Method nay giu dong bo ca hai phia cua quan he: parent co detail trong list, child co khoa ngoai tro ve parent.

## 4. So do luong du lieu khi session.save(prescription)

```text
Client code
    |
    | tao Prescription
    | tao PrescriptionDetail 1..n
    | prescription.addDetail(detail)
    v
Prescription object
    |
    | details chua cac PrescriptionDetail
    | moi detail.prescription tro ve Prescription
    v
session.save(prescription)
    |
    | Hibernate dua Prescription vao persistent context
    | cascade ALL lan truyen thao tac save xuong details
    v
Persistent Context
    |
    | flush / commit
    v
Database
    |
    | INSERT prescriptions
    | INSERT prescription_details voi prescription_id
    v
Don thuoc va toan bo chi tiet duoc luu thanh cong
```

Khi xoa:

```text
session.delete(prescription)
    |
    | cascade REMOVE
    v
DELETE prescription_details
DELETE prescriptions
```
