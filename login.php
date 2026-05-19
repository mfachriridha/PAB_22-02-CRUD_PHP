<?php
include "config.php";

$username = $_POST['username'];
$password = $_POST['password'];

if ($username === "admin") {
    $result = mysqli_query($connect, "SELECT * FROM users WHERE username='admin'");
    $row = mysqli_fetch_assoc($result);
    if ($row && $password === $row['password']) {
        echo json_encode(["status" => "success", "role" => "admin"]);
        exit;
    }
}

$result = mysqli_query($connect, "SELECT * FROM mahasiswa WHERE username='$username'");
if ($row = mysqli_fetch_assoc($result)) {
    if ($password === $row['password']) {
        echo json_encode([
            "status" => "success",
            "role" => "mahasiswa",
            "id" => $row['id'],
            "nama" => $row['nama'],
            "nim" => $row['nim']
        ]);
        exit;
    }
}

echo json_encode(["status" => "error", "message" => "Username atau password salah"]);
?>
