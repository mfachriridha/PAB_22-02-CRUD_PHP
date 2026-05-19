<?php
include "config.php";

$id = $_POST['id'];

if (!isset($_FILES['cv_file']) || $_FILES['cv_file']['error'] !== UPLOAD_ERR_OK) {
    echo json_encode(["status" => "error", "message" => "Gagal upload file"]);
    exit;
}

$file = $_FILES['cv_file'];
$ext = strtolower(pathinfo($file['name'], PATHINFO_EXTENSION));

if ($ext !== 'pdf') {
    echo json_encode(["status" => "error", "message" => "Hanya file PDF"]);
    exit;
}

if ($file['size'] > 2 * 1024 * 1024) {
    echo json_encode(["status" => "error", "message" => "Max 2MB"]);
    exit;
}

$dir = __DIR__ . "/uploads/cv/";
if (!is_dir($dir)) mkdir($dir, 0777, true);
$filename = "cv_{$id}_" . time() . ".$ext";
move_uploaded_file($file['tmp_name'], $dir . $filename);

mysqli_query($connect, "UPDATE mahasiswa SET cv_file='$filename' WHERE id='$id'");

echo json_encode(["status" => "success", "message" => "CV berhasil diupload"]);
?>
