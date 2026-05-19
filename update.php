<?php
include "config.php";
$id = $_POST['id'];
$nama = $_POST['nama'];
$nim = $_POST['nim'];
$jurusan = $_POST['jurusan'];

$query = "UPDATE mahasiswa SET nama='$nama', nim='$nim', jurusan='$jurusan' WHERE id='$id'";
if (mysqli_query($connect, $query)) {
    echo json_encode(["status" => "success", "message" => "Data diperbarui"]);
} else {
    echo json_encode(["status" => "error", "message" => "Gagal memperbarui data: "]);
}
?>