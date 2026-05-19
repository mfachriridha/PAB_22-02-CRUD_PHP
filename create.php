<?php
include "config.php";
$nama = $_POST['nama'];
$nim = $_POST['nim'];
$jurusan = $_POST['jurusan'];
$username = $_POST['username'];
$password = $_POST['password'];

$check = mysqli_query($connect, "SELECT id FROM mahasiswa WHERE username='$username'");
if (mysqli_num_rows($check) > 0) {
    echo json_encode(["status" => "error", "message" => "Username sudah digunakan"]);
    exit;
}

$query = "INSERT INTO mahasiswa (nama, nim, jurusan, username, password) VALUES ('$nama', '$nim', '$jurusan', '$username', '$password')";
if (mysqli_query($connect, $query)) {
    echo json_encode(["status" => "success", "message" => "Data ditambah"]);
} else {
    echo json_encode(["status" => "error", "message" => "Gagal menambah data"]);
}
?>
