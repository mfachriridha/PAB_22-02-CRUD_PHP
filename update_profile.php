<?php
include "config.php";

$id = $_POST['id'];
$username = $_POST['username'] ?? null;
$password = $_POST['password'] ?? null;
$profile_photo = $_POST['profile_photo'] ?? null;

if ($username) {
    $check = mysqli_query($connect, "SELECT id FROM mahasiswa WHERE username='$username' AND id != '$id'");
    if (mysqli_num_rows($check) > 0) {
        echo json_encode(["status" => "error", "message" => "Username sudah digunakan"]);
        exit;
    }
}

$updates = [];
if ($username) $updates[] = "username='$username'";
if ($password) $updates[] = "password='$password'";

if ($profile_photo) {
    $imgData = base64_decode($profile_photo);
    $dir = __DIR__ . "/uploads/photos/";
    if (!is_dir($dir)) mkdir($dir, 0777, true);
    $filename = "student_$id.jpg";
    file_put_contents($dir . $filename, $imgData);
    $updates[] = "profile_photo='$filename'";
}

if (!empty($updates)) {
    $query = "UPDATE mahasiswa SET " . implode(", ", $updates) . " WHERE id='$id'";
    mysqli_query($connect, $query);
}

echo json_encode(["status" => "success", "message" => "Profil diperbarui"]);
?>
