<?php
include "config.php";

$id = $_GET['id'];
$result = mysqli_query($connect, "SELECT id, nama, nim, jurusan, username, profile_photo, cv_file FROM mahasiswa WHERE id='$id'");
$row = mysqli_fetch_assoc($result);
echo json_encode($row);
?>
