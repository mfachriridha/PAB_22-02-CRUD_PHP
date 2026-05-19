<?php
include "config.php";

$id = $_POST['id'];
$nama = $_POST['nama'];
$nim = $_POST['nim'];
$jurusan = $_POST['jurusan'];
$username = $_POST['username'];
$password = $_POST['password'] ?? '';

if ($username) {
    $check = mysqli_query($connect, "SELECT id FROM mahasiswa WHERE username='$username' AND id != '$id'");
    if (mysqli_num_rows($check) > 0) {
        echo json_encode(["status" => "error", "message" => "Username sudah digunakan"]);
        exit;
    }
}

$setPassword = $password ? ", password='$password'" : "";
mysqli_query($connect, "UPDATE mahasiswa SET nama='$nama', nim='$nim', jurusan='$jurusan', username='$username' $setPassword WHERE id='$id'");

echo json_encode(["status" => "success", "message" => "Data mahasiswa diupdate"]);
?>
